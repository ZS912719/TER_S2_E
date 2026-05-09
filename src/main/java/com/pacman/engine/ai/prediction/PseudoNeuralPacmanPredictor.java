package com.pacman.engine.ai.prediction;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.Optional;

public class PseudoNeuralPacmanPredictor implements PacmanTrajectoryPredictor {

    @Override
    public Optional<Integer> predictFutureNode(Ghost ghost, GameState state, int stepsAhead) {
        Integer lastKnownPacmanNode = ghost.getLastKnownPacmanNode();

        if (lastKnownPacmanNode == null) {
            return Optional.empty();
        }

        Direction predictedDirection = predictDirection(ghost, state, lastKnownPacmanNode);

        int predictedNode = projectNode(
                state.getMazeMap(),
                lastKnownPacmanNode,
                predictedDirection,
                stepsAhead
        );

        return Optional.of(predictedNode);
    }

    private Direction predictDirection(Ghost ghost, GameState state, int pacmanNode) {
        MazeMap maze = state.getMazeMap();

        Direction bestDirection = Direction.LEFT;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (Direction direction : Direction.values()) {
            Integer next = maze.getNeighborInDirection(pacmanNode, direction);

            if (next == null) {
                continue;
            }

            double score = 0.0;

            // Pac-Man a tendance à s'éloigner du fantôme.
            int currentDistance = maze.manhattanDistance(pacmanNode, ghost.getNodeId());
            int nextDistance = maze.manhattanDistance(next, ghost.getNodeId());
            score += (nextDistance - currentDistance) * 2.5;

            // Pac-Man préfère les intersections/sorties.
            score += maze.getNeighbors(next).size() * 1.0;

            // Évite les cul-de-sac.
            if (maze.getNeighbors(next).size() <= 1) {
                score -= 4.0;
            }

            // Petite stabilité : continuer dans une direction plausible.
            if (direction == inferPacmanDirectionFromState(state, pacmanNode)) {
                score += 1.5;
            }

            if (score > bestScore) {
                bestScore = score;
                bestDirection = direction;
            }
        }

        return bestDirection;
    }

    private Direction inferPacmanDirectionFromState(GameState state, int pacmanNode) {
        MazeMap maze = state.getMazeMap();
        int previous = state.getPacman().getPreviousNodeId();

        for (Direction direction : Direction.values()) {
            Integer next = maze.getNeighborInDirection(previous, direction);

            if (next != null && next == pacmanNode) {
                return direction;
            }
        }

        return Direction.LEFT;
    }

    private int projectNode(MazeMap maze, int startNode, Direction direction, int steps) {
        int current = startNode;

        for (int i = 0; i < steps; i++) {
            Integer next = maze.getNeighborInDirection(current, direction);

            if (next == null) {
                break;
            }

            current = next;
        }

        return current;
    }
}