package com.pacman.engine.ai.ghosts;


import com.pacman.engine.GameState;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.ai.movement.GhostMovementHelper;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;

import java.util.Random;

public class RandomMoveAI implements GhostAI {

    private final Random random = new Random();

    @Override
    public Direction getNextDirection(Ghost ghost, GameState state) {
        if (ghost.isInsideGhostHouse() && ghost.hasForcedExitStep()) {
            Integer nextNode = ghost.nextForcedExitNode();
            if (nextNode == null) {
                return ghost.getDirection();
            }

            return GhostMovementHelper.calculateDirection(
                    ghost.getNodeId(),
                    nextNode,
                    state.getMazeMap(),
                    ghost.getDirection()
            );
        }

        return GhostMovementHelper.getSmoothedRandomDirection(ghost, state, random);
    }
}