// path/to/com/pacman/engine/GameEngine.java
package com.pacman.engine;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.pacman.engine.ai.cartographer.CartographerSharingService;
import com.pacman.engine.ai.core.AiRegistry;
import com.pacman.engine.ai.perception.PerceptionService;
import com.pacman.engine.ai.swarm.SwarmBeliefService;
import com.pacman.engine.ai.swarm.SwarmCommunicationService;
import com.pacman.engine.entities.EntityState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.handlers.APIHandler;
import com.pacman.engine.handlers.CollisionHandler;
import com.pacman.engine.handlers.PickupHandler;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.GhostConfig;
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
    private WorldFactory worldFactory;
    private final AiRegistry aiRegistry;
    private final APIHandler apiHandler;
    private final PerceptionService perceptionService = new PerceptionService(4);
    private final CartographerSharingService cartographerSharingService = new CartographerSharingService(3);
    private MazeMap liveMaze;
    private Set<Integer> liveCoins;
    private Set<Integer> liveBigCoins;
    private List<EntityStateSnapshot> savedEntityStates;

    @Getter
    private float ghostMoveCooldown = 0f;
    @Getter
    private static final float GHOST_MOVE_INTERVAL = 0.35f;
    @Getter @Setter
    private float moveInterval = 0.25f;
    private final ReplayRepository replayRepository;

    private int playbackIndex = 0;
    @Getter
    private boolean isReplaying = false;
    private ReplayMetadata metadata;
    private final List<ReplayFrame> recordedFrames = new ArrayList<>();
    private final SwarmCommunicationService swarmCommunicationService = new SwarmCommunicationService();
    private final SwarmBeliefService swarmBeliefService = new SwarmBeliefService();

    @Getter @Setter
    private boolean replayPaused = false;
    @Getter @Setter
    private float replaySpeed = 1.0f;
    private float frameAccumulator = 0f;
    @Setter @Getter
    private boolean comparativeMode = false;
    @Getter
    private int comparisonSteps = 0;
    @Getter
    private boolean comparisonGameOver = false;
    @Getter
    private final Set<Integer> visitedNodesByGhosts = new HashSet<>();
    @Getter
    private boolean gameOver=false;
    @Getter @Setter
    private List<GhostConfig> lastGhostConfig;
    @Getter @Setter
    private int lastWidth;
    @Getter @Setter
    private int lastHeight;

    public GameEngine(GameState state, CollisionHandler colHandler, PickupHandler pickHandler, ReplayRepository repo, WorldFactory wF, AiRegistry aireg, APIHandler apih) {
        this.state = state;
        this.collisionHandler = colHandler;
        this.pickupHandler = pickHandler;
        this.replayRepository = repo;
        this.worldFactory =wF;
        this.aiRegistry=aireg;
        this.apiHandler=apih;
    }



    public void update(float delta) {
        if(gameOver){
            return;
        }
        if(state.isWin()||state.isLoss()){
            gameOver=true;
            return;
        }
        if (isReplaying) {
            if (!replayPaused && !comparisonGameOver) {
                frameAccumulator += replaySpeed;
                while (frameAccumulator >= 1.0f) {
                    applyNextReplayFrame();
                    if (comparativeMode) {
                        comparisonSteps++;
                        checkComparisonCollision();
                    }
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
        Integer next = state.getMazeMap().getNeighborInDirection(pacman.getNodeId(), direction);

        if (next == null) {
            return false;
        }

        pacman.setPreviousNodeId(pacman.getNodeId());
        pacman.setNodeId(next);
        pacman.setDirection(direction);

        state.recordPacmanTrail(next);
        pickupHandler.handle(next, state);
        return true;
    }

    public void updateGhosts() {

        // 1. Perception + mise à jour des cartes internes
        for (Ghost ghost : state.getGhosts()) {
            perceptionService.computePerception(ghost, state);
        }

        // 2. Communication / croyance / partage
        swarmCommunicationService.sharePacmanMemory(state.getGhosts());
        swarmBeliefService.updateBeliefs(state);

        cartographerSharingService.shareFromCartographers(
                state.getGhosts(),
                state.getMazeMap()
        );

        // 3. Choix des directions + application du mouvement
        for (Ghost ghost : state.getGhosts()) {

            if (ghost.isInsideGhostHouse() && ghost.hasForcedExitStep()) {
                Integer nextNode = ghost.nextForcedExitNode();

                if (nextNode != null) {
                    ghost.setPreviousNodeId(ghost.getNodeId());

                    Direction nextDir = ghost.getAI().getNextDirection(ghost, state);
                    ghost.setDirection(nextDir);

                    ghost.setNodeId(nextNode);
                    ghost.pollNextForcedExitNode();

                    if (!ghost.hasForcedExitStep()) {
                        ghost.setInsideGhostHouse(false);
                    }

                    ghost.rememberRecentNode(nextNode);
                    ghost.rememberTrailNode(nextNode);

                    state.recordGhostTrail(ghost.getNodeId());
                    continue;
                }
            }

            Direction nextDir = ghost.getAI().getNextDirection(ghost, state);

            Integer nextNode = getNextNodeForGhost(ghost, nextDir);

            if (nextNode != null) {
                ghost.setPreviousNodeId(ghost.getNodeId());
                ghost.setNodeId(nextNode);
                ghost.setDirection(nextDir);

                ghost.rememberTrailNode(nextNode);
                ghost.rememberRecentNode(nextNode);
            }

            ejectGhostIfStuckInWall(ghost);

            state.recordGhostTrail(ghost.getNodeId());
        }
    }

    private Integer getNextNodeForGhost(Ghost ghost, Direction direction) {
        MazeMap maze = state.getMazeMap();

        Integer normalNext = maze.getNeighborInDirection(
                ghost.getNodeId(),
                direction
        );

        if (normalNext != null) {
            return normalNext;
        }

        if (!ghost.isPhasing()) {
            return null;
        }

        int row = maze.getRow(ghost.getNodeId());
        int col = maze.getCol(ghost.getNodeId());

        int nextRow = row;
        int nextCol = col;

        switch (direction) {
            case UP -> nextRow--;
            case DOWN -> nextRow++;
            case LEFT -> nextCol--;
            case RIGHT -> nextCol++;
            default -> {
                return null;
            }
        }

        if (nextRow < 0 || nextRow >= maze.getHeight()) {
            return null;
        }

        if (nextCol < 0 || nextCol >= maze.getWidth()) {
            return null;
        }

        return maze.getNodeId(nextRow, nextCol);
    }

    private void ejectGhostIfStuckInWall(Ghost ghost) {
        MazeMap maze = state.getMazeMap();

        if (ghost.isPhasing()) {
            return;
        }

        if (maze.isValidNode(ghost.getNodeId())) {
            return;
        }

        Integer nearestValidNode = findNearestValidNode(ghost.getNodeId(), maze);

        if (nearestValidNode != null) {
            ghost.setPreviousNodeId(nearestValidNode);
            ghost.setNodeId(nearestValidNode);
            ghost.rememberRecentNode(nearestValidNode);
        }
    }

    private Integer findNearestValidNode(int startNode, MazeMap maze) {
        int startRow = maze.getRow(startNode);
        int startCol = maze.getCol(startNode);

        Integer bestNode = null;
        int bestDistance = Integer.MAX_VALUE;

        for (Integer node : maze.navigationGraph.keySet()) {
            int distance =
                    Math.abs(maze.getRow(node) - startRow)
                            + Math.abs(maze.getCol(node) - startCol);

            if (distance < bestDistance) {
                bestDistance = distance;
                bestNode = node;
            }
        }

        return bestNode;
    }

    private void runNormalTick(float delta) {
        state.update(delta);
        ghostMoveCooldown -= delta;
        if (ghostMoveCooldown <= 0f) {
            updateGhosts();
            ghostMoveCooldown = getGhostMoveInterval();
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

        if (comparativeMode) {
           float frameTime = 0.0166f;
           ghostMoveCooldown -= frameTime;

            if (ghostMoveCooldown <= 0f) {
                for (Ghost ghost : state.getGhosts()) {
                    ghost.setPreviousNodeId(ghost.getNodeId());
                }
                updateGhosts();
                ghostMoveCooldown = GHOST_MOVE_INTERVAL;
            }
        } else {
            for (Ghost ghost : state.getGhosts()) {
                EntityState s = frame.getGhosts().get(ghost.getName());
                if (s != null) {
                    ghost.setNodeId(s.getNodeId());
                    ghost.setDirection(s.getDirection());
                }
            }
        }
    }

    public void startReplay(String path) throws IOException {
        this.saveLiveState();
        ReplaySession session = replayRepository.load(path);
        this.metadata = session.getMetadata();

        MazeMap originalMaze = metadata.getMazeFile();
        state.setMazeMap(originalMaze);

        this.worldFactory = new WorldFactory(originalMaze, aiRegistry);

        List<GhostConfig> replayConfigs = new ArrayList<>();
        Map<String, String> savedAIs = metadata.getGhostAIs();

        if (savedAIs == null || savedAIs.isEmpty()) {
            String[] colors = {"Blue", "Pink", "Green", "White"};
            for (int i = 0; i < metadata.getGhostCount(); i++) {
                replayConfigs.add(new GhostConfig(colors[i % 4], "RANDOM"));
            }
        } else {
            for (Map.Entry<String, String> entry : savedAIs.entrySet()) {
                replayConfigs.add(new GhostConfig(entry.getKey(), entry.getValue()));
            }
        }

        List<Ghost> replayGhosts = worldFactory.createCustomGhosts(replayConfigs);
        state.getGhosts().clear();
        state.getGhosts().addAll(replayGhosts);

        Set<Integer> replayBigCoins = worldFactory.createBigCoins(state.getPacman().getNodeId());
        Set<Integer> replayCoins = worldFactory.createCoins(state.getPacman().getNodeId(), replayBigCoins);

        state.replaceItems(replayCoins, replayBigCoins);

        this.recordedFrames.clear();
        this.recordedFrames.addAll(session.getFrames());
        this.playbackIndex = 0;
        this.isReplaying = true;
    }

    public void initializeRecording(long seed, int width, int height) {
        this.recordedFrames.clear();
        Map<String, String> ghostAIs = new HashMap<>();
        for (Ghost ghost : state.getGhosts()) {
            ghostAIs.put(
                    ghost.getName(),
                    ghost.getAiType()
            );
        }
        this.metadata = new ReplayMetadata(
                state.getGhosts().size(),
                width,
                height,
                seed,
                ghostAIs
        );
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

    public void startNewCustomGame(List<GhostConfig> ghostConfigs, int width, int height) throws JsonProcessingException {
        this.isReplaying = false;
        this.gameOver=false;
        this.lastGhostConfig = ghostConfigs;
        this.lastWidth = width;
        this.lastHeight = height;
        int randomSeed=(int) (Math.random() * 1000000);
        MazeMap newMaze = apiHandler.createNewMaze(width, height, randomSeed);
        state.setMazeMap(newMaze);
        this.worldFactory = new WorldFactory(newMaze,aiRegistry);

        Pacman tempPacman = worldFactory.createPacman();
        state.getPacman().setNodeId(tempPacman.getNodeId());
        state.getPacman().setPreviousNodeId(tempPacman.getNodeId());
        state.getPacman().setDirection(tempPacman.getDirection());
        state.setPacmanSpawnNode(tempPacman.getNodeId());

        Set<Integer> newBigCoins = worldFactory.createBigCoins(tempPacman.getNodeId());
        Set<Integer> newCoins = worldFactory.createCoins(tempPacman.getNodeId(), newBigCoins);

        state.resetLives();
        state.replaceItems(newCoins, newBigCoins);

        List<Ghost> newGhosts = worldFactory.createCustomGhosts(ghostConfigs);
        state.getGhosts().clear();
        state.getGhosts().addAll(newGhosts);

        state.clearPacmanTrail();
        state.recordPacmanTrail(tempPacman.getNodeId());
        initializeRecording(randomSeed, width, height);
    }

    public void startComparison(String replayPath, List<GhostConfig> configs) throws IOException {
        this.startReplay(replayPath);

        this.setComparativeMode(true);
        this.comparisonSteps = 0;
        this.comparisonGameOver = false;

        List<Ghost> newGhosts = worldFactory.createCustomGhosts(configs);
        state.getGhosts().clear();
        state.getGhosts().addAll(newGhosts);
    }

    private void checkComparisonCollision() {
        if (collisionHandler.checkCollisionsComp(state)) {
            comparisonGameOver = true;
            System.out.println("Comparison over! Coups until capture: " + comparisonSteps);
        }
    }

    public float getGhostMoveInterval() {
        return moveInterval;
    }

    public float getPacmanMoveInterval() {
        return moveInterval;
    }
    public boolean isWin(){
        return state.isWin();
    }

    public List<Integer> getValidMoves(int nodeId) {
        return state.getMazeMap().getNeighbors(nodeId);
           }
}
