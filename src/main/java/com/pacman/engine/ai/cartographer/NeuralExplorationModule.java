package com.pacman.engine.ai.cartographer;

import com.pacman.engine.entities.Ghost;
import com.pacman.engine.GameState;
import com.pacman.engine.model.MazeMap;

public class NeuralExplorationModule {

    public double scoreExploration(Ghost ghost, GameState state, int candidateNode) {
        MazeMap maze = state.getMazeMap();

        double unknownAround = countUnknownAround(ghost, maze, candidateNode);
        double alreadyKnownPenalty = ghost.getInternalMap().isKnown(candidateNode) ? -1.0 : 2.0;
        double revisitPenalty = ghost.getInternalMap().getTile(candidateNode).isPresent() ? -0.3 : 0.0;

        return unknownAround + alreadyKnownPenalty + revisitPenalty;
    }

    private double countUnknownAround(Ghost ghost, MazeMap maze, int node) {
        int unknown = 0;

        for (int neighbor : maze.getNeighbors(node)) {
            if (!ghost.getInternalMap().isKnown(neighbor)) {
                unknown++;
            }
        }

        return unknown;
    }
}