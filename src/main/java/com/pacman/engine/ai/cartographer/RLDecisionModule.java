package com.pacman.engine.ai.cartographer;

import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.GameState;
import com.pacman.engine.model.MazeMap;

public class RLDecisionModule {

    public double scoreAction(Ghost ghost, GameState state, Direction direction) {
        MazeMap maze = state.getMazeMap();

        Integer next = maze.getNeighborInDirection(ghost.getNodeId(), direction);

        if (next == null) {
            return -100.0;
        }

        double reward = 0.0;

        if (!ghost.getInternalMap().isKnown(next)) {
            reward += 5.0;
        }

        reward += maze.getNeighbors(next).size() * 0.5;

        if (direction == ghost.getDirection()) {
            reward += 0.3;
        }

        if (next == ghost.getPreviousNodeId()) {
            reward -= 3.0;
        }

        if (ghost.wasRecentlyVisited(next)) {
            reward -= 6.0;
        }

        return reward;
    }
}