package com.pacman.engine.ai.pacman;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomPacmanAI implements PacmanAI {

    private final Random random;

    public RandomPacmanAI() {
        this.random = new Random();
    }

    public RandomPacmanAI(long seed) {
        this.random = new Random(seed);
    }

    public Direction getNextDirection(Pacman pacman, GameState state) {
        List<Direction> possibleDirections = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            if (state.getMazeMap().getNeighborInDirection(pacman.getNodeId(), dir) != null) {
                possibleDirections.add(dir);
            }
        }

        if (possibleDirections.isEmpty()) {
            return Direction.UP;
        }

        if (possibleDirections.size() > 1 && pacman.getDirection() != null) {
            possibleDirections.remove(pacman.getDirection().getOpposite());
        }

        return possibleDirections.get(random.nextInt(possibleDirections.size()));
    }
}
