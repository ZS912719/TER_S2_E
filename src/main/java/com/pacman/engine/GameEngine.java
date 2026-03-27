package com.pacman.engine;

public class GameEngine {
    private final GameState state;

    public GameEngine(GameState state) {
        this.state = state;
    }

    public boolean movePacman(Direction direction) {
        Pacman pacman = state.getPacman();
        Integer next = state.getMazeMap().getNeighborInDirection(pacman.getNodeId(), direction);

        if (next == null) {
            return false;
        }

        pacman.setNodeId(next);
        pacman.setDirection(direction);
        return true;
    }

    public boolean moveGhost(Ghost ghost, Direction direction) {
        Integer next = state.getMazeMap().getNeighborInDirection(ghost.getNodeId(), direction);

        if (next == null) {
            return false;
        }

        ghost.setNodeId(next);
        ghost.setDirection(direction);
        return true;
    }
}