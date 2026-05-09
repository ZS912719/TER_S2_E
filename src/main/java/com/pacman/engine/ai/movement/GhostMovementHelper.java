package com.pacman.engine.ai.movement;


import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class GhostMovementHelper {

    private GhostMovementHelper() {}

    public static Direction getSmoothedRandomDirection(Ghost ghost, GameState state, Random random) {
        MazeMap map = state.getMazeMap();
        int currentNode = ghost.getNodeId();
        int previousNode = ghost.getPreviousNodeId();
        Direction currentDirection = ghost.getDirection();

        List<Direction> validDirections = new ArrayList<>();

        for (Direction dir : Direction.values()) {
            Integer next = map.getNeighborInDirection(currentNode, dir);
            if (next != null) {
                validDirections.add(dir);
            }
        }

        if (validDirections.isEmpty()) {
            return currentDirection;
        }

        if (validDirections.size() == 1) {
            return validDirections.get(0);
        }

        Direction reverseDirection = null;
        for (Direction dir : validDirections) {
            Integer next = map.getNeighborInDirection(currentNode, dir);
            if (next != null && next == previousNode) {
                reverseDirection = dir;
                break;
            }
        }

        List<Direction> preferred = new ArrayList<>(validDirections);
        if (reverseDirection != null && preferred.size() > 1) {
            preferred.remove(reverseDirection);
        }

        // Promotes continuity
        if (preferred.contains(currentDirection) && random.nextFloat() < 0.70f) {
            return currentDirection;
        }

        // Sometimes it turns without immediately reversing
        if (!preferred.isEmpty() && random.nextFloat() < 0.90f) {
            List<Direction> shuffled = new ArrayList<>(preferred);
            Collections.shuffle(shuffled, random);

            for (Direction dir : shuffled) {
                if (dir != currentDirection) {
                    return dir;
                }
            }

            return shuffled.get(0);
        }

        // Rare U-turn
        if (reverseDirection != null) {
            return reverseDirection;
        }

        Collections.shuffle(validDirections, random);
        return validDirections.get(0);
    }

    public static Direction calculateDirection(int from, int to, MazeMap map, Direction fallback) {
        int fromRow = map.getRow(from);
        int fromCol = map.getCol(from);
        int toRow = map.getRow(to);
        int toCol = map.getCol(to);

        if (toRow < fromRow) return Direction.UP;
        if (toRow > fromRow) return Direction.DOWN;

        if (fromRow == toRow) {
            if (fromCol == 0 && toCol == map.getWidth() - 1) {
                return Direction.LEFT;
            }
            if (fromCol == map.getWidth() - 1 && toCol == 0) {
                return Direction.RIGHT;
            }

            if (toCol < fromCol) return Direction.LEFT;
            if (toCol > fromCol) return Direction.RIGHT;
        }

        return fallback;
    }
}