package com.pacman.engine.ai.movement;

import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;

public class MovementScoringHelper {

    private MovementScoringHelper() {}

    public static double antiOscillationScore(
            Ghost ghost,
            int nextNode,
            Direction direction
    ) {
        double score = 0.0;

        if (nextNode == ghost.getPreviousNodeId()) {
            score -= 12.0;
        }

        if (ghost.wasRecentlyVisited(nextNode)) {
            score -= 7.0;
        }

        if (direction == ghost.getDirection()) {
            score += 1.2;
        }

        return score;
    }
}