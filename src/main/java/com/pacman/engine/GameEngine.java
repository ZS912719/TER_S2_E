package com.pacman.engine;

import lombok.Getter;

public class GameEngine {
    @Getter
    private final GameState state;
    private final CollisionHandler collisionHandler;
    private final PickupHandler pickupHandler;

    @Getter
    private float ghostMoveCooldown = 0f;
    @Getter
    private static final float GHOST_MOVE_INTERVAL = 0.35f;

    public GameEngine(GameState state, CollisionHandler colHandler, PickupHandler pickHandler) {
        this.state = state;
        this.collisionHandler = colHandler;
        this.pickupHandler = pickHandler;
    }

    public void update(float delta){
        state.update(delta);

        ghostMoveCooldown -= delta;
        if (ghostMoveCooldown <= 0f) {
            updateGhosts();
            ghostMoveCooldown = GHOST_MOVE_INTERVAL;
        }

        collisionHandler.checkCollisions(state);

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
        pickupHandler.handle(next,state);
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

        if (next == null) {
            return ;
        }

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

}