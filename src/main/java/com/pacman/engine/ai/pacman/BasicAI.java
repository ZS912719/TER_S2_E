package com.pacman.engine.ai.pacman;

import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;
import com.pacman.engine.GameState;
import com.pacman.engine.entities.Pacman;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/*
This is the baseline pacman's AI and it takes random moves!
*/
public class BasicAI implements PacmanAI {
    
    private final Random random = new Random();

    @Override
    public Direction getNextDirection(Pacman pacman, GameState state) {
        return getSmoothedRandomDirection(pacman, state, random);
    }

    private Direction getSmoothedRandomDirection(Pacman pacman, GameState state, Random random) {
        MazeMap map = state.getMazeMap();
        int currentNode = pacman.getNodeId();
        int previousNode = pacman.getPreviousNodeId();
        Direction currentDirection = pacman.getDirection();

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
}

