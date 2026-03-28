package com.pacman.engine;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameEngine {
    @Getter
    private final GameState state;
    private final Random random = new Random();

    @Getter
    private float ghostMoveCooldown = 0f;
    public static final float GHOST_MOVE_INTERVAL = 0.35f;

    public GameEngine(GameState state) {
        this.state = state;
    }

    public void update(float delta) {
        state.update(delta);

        ghostMoveCooldown -= delta;
        if (ghostMoveCooldown <= 0f) {
            updateGhosts();
            ghostMoveCooldown = GHOST_MOVE_INTERVAL;
        }

        checkCollisions();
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
        handlePacmanPickup(next);
        checkCollisions();
        return true;
    }

    public boolean moveGhost(Ghost ghost, Direction direction) {
        ghost.setPreviousNodeId(ghost.getNodeId());
        Integer next = state.getMazeMap().getNeighborInDirection(ghost.getNodeId(), direction);

        if (next == null) {
            return false;
        }

        ghost.setNodeId(next);
        ghost.setDirection(direction);
        return true;
    }

    private void handlePacmanPickup(int nodeId) {
        if (state.hasBigCoin(nodeId)) {
            state.collectBigCoin(nodeId);
            return;
        }

        if (state.hasCoin(nodeId)) {
            state.collectCoin(nodeId);
        }
    }

    private void updateGhosts() {
        for (Ghost ghost : state.getGhosts()) {
            if (ghost.isInsideGhostHouse()) {
                moveGhostAlongForcedExit(ghost);
            } else {
                moveGhostRandomly(ghost);
            }
        }
    }

    private void moveGhostAlongForcedExit(Ghost ghost) {
        if (ghost.hasForcedExitStep()) {
            Integer next = ghost.pollNextForcedExitNode();
            if (next != null) {
                ghost.setPreviousNodeId(ghost.getNodeId());
                ghost.setNodeId(next);
            }
        }

        if (!ghost.hasForcedExitStep()) {
            ghost.setInsideGhostHouse(false);
        }
    }

    private void moveGhostRandomly(Ghost ghost) {
        List<Direction> directions = new ArrayList<>(List.of(
                Direction.UP,
                Direction.DOWN,
                Direction.LEFT,
                Direction.RIGHT
        ));

        Collections.shuffle(directions, random);

        for (Direction direction : directions) {
            if (moveGhost(ghost, direction)) {
                return;
            }
        }
    }

    private void checkCollisions() {
        int pacmanNode = state.getPacman().getNodeId();

        for (Ghost ghost : state.getGhosts()) {
            if (ghost.getNodeId() == pacmanNode) {
                if (state.areGhostsEdible()) {
                    ghost.respawn();
                } else {
                    state.respawnPacman();
                }
                return;
            }
        }
    }
}