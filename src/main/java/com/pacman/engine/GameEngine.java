// path/to/com/pacman/engine/GameEngine.java
package com.pacman.engine;

import com.pacman.engine.entities.EntityState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.handlers.CollisionHandler;
import com.pacman.engine.handlers.PickupHandler;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;
import com.pacman.engine.replay.ReplayFrame;
import com.pacman.engine.replay.ReplayMetadata;
import com.pacman.engine.replay.ReplayRepository;
import com.pacman.engine.replay.ReplaySession;
import lombok.Getter;
import lombok.Setter;

import java.io.IOException;
import java.util.*;

public class GameEngine {
    @Getter
    private final GameState state;
    private final CollisionHandler collisionHandler;
    private final PickupHandler pickupHandler;

    private MazeMap liveMaze;
    private Set<Integer> liveCoins;
    private Set<Integer> liveBigCoins;
    private List<EntityStateSnapshot> savedEntityStates;

    @Getter
    private float ghostMoveCooldown = 0f;
    @Getter
    private static final float GHOST_MOVE_INTERVAL = 0.35f;

    private final ReplayRepository replayRepository;

    private int playbackIndex = 0;
    @Getter
    private boolean isReplaying = false;
    private ReplayMetadata metadata;
    private final List<ReplayFrame> recordedFrames = new ArrayList<>();

    @Getter @Setter
    private boolean replayPaused = false;
    @Getter @Setter
    private float replaySpeed = 1.0f;

    public GameEngine(GameState state, CollisionHandler colHandler, PickupHandler pickHandler, ReplayRepository repo) {
        this.state = state;
        this.collisionHandler = colHandler;
        this.pickupHandler = pickHandler;
        this.replayRepository = repo;
    }

    private float frameAccumulator = 0f;

    public void update(float delta) {
        if (isReplaying) {
            if (!replayPaused) {
                frameAccumulator += replaySpeed;
                while (frameAccumulator >= 1.0f) {
                    applyNextReplayFrame();
                    frameAccumulator -= 1.0f;
                }
            }
            return;
        }
        runNormalTick(delta);
        recordFrame();
    }

    public boolean movePacman(Direction direction) {
        Pacman pacman = state.getPacman();
        pacman.setPreviousNodeId(pacman.getNodeId());
        Integer next = state.getMazeMap().getNeighborInDirection(pacman.getNodeId(), direction);

        if (next == null) {
            return false;
        }

        pacman.setNodeId(next);
        pacman.setDirection(direction);
        pickupHandler.handle(next, state);
        return true;
    }

    private void updateGhosts() {
        for (Ghost ghost : state.getGhosts()) {
            if (ghost.isInsideGhostHouse() && ghost.hasForcedExitStep()) {
                Integer nextNode = ghost.nextForcedExitNode();
                if (nextNode != null) {
                    ghost.setPreviousNodeId(ghost.getNodeId());
                    Direction nextDir = ghost.getAI().getNextDirection(ghost, state);
                    ghost.setDirection(nextDir);
                    ghost.setNodeId(nextNode);
                    handleGhostHouseExit(ghost);
                }
            } else {
                Direction nextDir = ghost.getAI().getNextDirection(ghost, state);
                moveGhost(ghost, nextDir);
            }
        }
    }

    public void moveGhost(Ghost ghost, Direction direction) {
        ghost.setPreviousNodeId(ghost.getNodeId());
        Integer next = state.getMazeMap().getNeighborInDirection(ghost.getNodeId(), direction);
        if (next == null) return;
        ghost.setNodeId(next);
        ghost.setDirection(direction);
    }

    private void handleGhostHouseExit(Ghost ghost) {
        if (ghost.isInsideGhostHouse()) {
            ghost.pollNextForcedExitNode();
            if (!ghost.hasForcedExitStep()) {
                ghost.setInsideGhostHouse(false);
            }
        }
    }

    private void runNormalTick(float delta) {
        state.update(delta);
        ghostMoveCooldown -= delta;
        if (ghostMoveCooldown <= 0f) {
            updateGhosts();
            ghostMoveCooldown = GHOST_MOVE_INTERVAL;
        }
        collisionHandler.checkCollisions(state);
    }

    private void recordFrame() {
        var ghosts = state.getGhosts().stream()
                .collect(java.util.stream.Collectors.toMap(
                        Ghost::getName,
                        g -> new EntityState(g.getNodeId(), g.getDirection())
                ));

        recordedFrames.add(new ReplayFrame(
                new EntityState(state.getPacman().getNodeId(), state.getPacman().getDirection()),
                ghosts,
                state.getPacman().isPowered()
        ));
    }

    private void applyNextReplayFrame() {
        if (recordedFrames.isEmpty() || playbackIndex >= recordedFrames.size()) {
            stopReplayAndRestore();
            return;
        }

        ReplayFrame frame = recordedFrames.get(playbackIndex++);
        state.getPacman().setNodeId(frame.getPacman().getNodeId());
        state.getPacman().setDirection(frame.getPacman().getDirection());
        state.getPacman().setPowered(frame.isPacmanPowered());

        for (Ghost ghost : state.getGhosts()) {
            EntityState s = frame.getGhosts().get(ghost.getName());
            if (s != null) {
                ghost.setNodeId(s.getNodeId());
                ghost.setDirection(s.getDirection());
            }
        }
    }

    public void startReplay(String path) throws IOException {
        this.saveLiveState();
        ReplaySession session = replayRepository.load(path);
        this.metadata = session.getMetadata();
        MazeMap originalMaze = replayRepository.loadMaze(metadata.getMazeFile());
        state.setMazeMap(originalMaze);

        WorldFactory tempFactory = new WorldFactory(originalMaze);
        Set<Integer> replayBigCoins = tempFactory.createBigCoins(state.getPacman().getNodeId());
        Set<Integer> replayCoins = tempFactory.createCoins(state.getPacman().getNodeId(), replayBigCoins);

        state.replaceItems(replayCoins, replayBigCoins);
        this.recordedFrames.clear();
        this.recordedFrames.addAll(session.getFrames());
        this.playbackIndex = 0;
        this.isReplaying = true;
    }

    public void initializeRecording(String mazeName) {
        this.recordedFrames.clear();
        this.metadata = new ReplayMetadata(mazeName, state.getGhosts().size(), new HashMap<>());
    }

    public void saveSession(String fileName) throws IOException {
        if (metadata == null) throw new IllegalStateException("Metadata not initialized.");
        ReplaySession session = new ReplaySession(metadata, new ArrayList<>(recordedFrames));
        replayRepository.save(fileName, session);
    }

    private void saveLiveState() {
        this.liveMaze = state.getMazeMap();
        this.liveCoins = new HashSet<>(state.getCoins());
        this.liveBigCoins = new HashSet<>(state.getBigCoins());

        this.savedEntityStates = new ArrayList<>();
        this.savedEntityStates.add(new EntityStateSnapshot(state.getPacman().getNodeId(), state.getPacman().getDirection()));
        for (Ghost ghost : state.getGhosts()) {
            this.savedEntityStates.add(new EntityStateSnapshot(ghost.getNodeId(), ghost.getDirection()));
        }
    }

    private void stopReplayAndRestore() {
        this.isReplaying = false;
        if (liveMaze != null) {
            state.setMazeMap(liveMaze);
            state.replaceItems(liveCoins, liveBigCoins);

            if (savedEntityStates != null && !savedEntityStates.isEmpty()) {
                EntityStateSnapshot pSnap = savedEntityStates.get(0);
                state.getPacman().setNodeId(pSnap.nodeId);
                state.getPacman().setDirection(pSnap.direction);

                List<Ghost> ghosts = state.getGhosts();
                for (int i = 0; i < ghosts.size(); i++) {
                    if (i + 1 < savedEntityStates.size()) {
                        EntityStateSnapshot gSnap = savedEntityStates.get(i + 1);
                        ghosts.get(i).setNodeId(gSnap.nodeId);
                        ghosts.get(i).setDirection(gSnap.direction);
                    }
                }
            }
        }
        this.playbackIndex = 0;
        System.out.println("Replay finished. Back to current game.");
    }

    private static class EntityStateSnapshot {
        final int nodeId;
        final Direction direction;

        EntityStateSnapshot(int nodeId, Direction direction) {
            this.nodeId = nodeId;
            this.direction = direction;
        }
    }
}