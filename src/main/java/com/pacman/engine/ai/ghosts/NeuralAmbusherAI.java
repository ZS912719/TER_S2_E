package com.pacman.engine.ai.ghosts;

import com.pacman.engine.GameState;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.ai.movement.MovementScoringHelper;
import com.pacman.engine.ai.prediction.PacmanTrajectoryPredictor;
import com.pacman.engine.ai.prediction.SharedPredictors;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class NeuralAmbusherAI implements GhostAI {

    private static final int PACMAN_MEMORY_LIMIT = 90;
    private static final int PREDICTION_STEPS = 5;

    private final PacmanTrajectoryPredictor predictor =
            SharedPredictors.getPacmanPredictor();

    @Override
    public Direction getNextDirection(Ghost ghost, GameState state) {
        MazeMap maze = state.getMazeMap();

        if (ghost.getLastKnownPacmanNode() != null
                && ghost.getTicksSincePacmanSeen() <= PACMAN_MEMORY_LIMIT) {

            Optional<Integer> predictedTarget =
                    predictor.predictFutureNode(ghost, state, PREDICTION_STEPS);

            if (predictedTarget.isPresent()) {
                return chooseBestDirectionTowardTarget(
                        ghost,
                        maze,
                        predictedTarget.get(),
                        true
                );
            }
        }

        return explore(ghost, state);
    }

    private Direction explore(Ghost ghost, GameState state) {
        MazeMap maze = state.getMazeMap();

        Integer nearestUnknown = findNearestUnknownNode(ghost, maze);

        if (nearestUnknown != null) {
            return chooseBestDirectionTowardTarget(
                    ghost,
                    maze,
                    nearestUnknown,
                    false
            );
        }

        return chooseRandomValidDirection(ghost, maze);
    }

    private Direction chooseBestDirectionTowardTarget(
            Ghost ghost,
            MazeMap maze,
            int targetNode,
            boolean aggressive
    ) {
        Map<Direction, Double> scores = new EnumMap<>(Direction.class);

        for (Direction direction : Direction.values()) {
            Integer next = maze.getNeighborInDirection(ghost.getNodeId(), direction);

            if (next == null) {
                continue;
            }

            double score = 0.0;

            score += scoreTowardTarget(
                    maze,
                    ghost.getNodeId(),
                    next,
                    targetNode
            ) * (aggressive ? 7.0 : 4.0);

            if (!ghost.getInternalMap().isKnown(next)) {
                score += aggressive ? 0.5 : 6.0;
            }

            score += MovementScoringHelper.antiOscillationScore(ghost, next, direction);

            score += maze.getNeighbors(next).size() * 0.3;

            scores.put(direction, score);
        }

        return bestDirection(scores, ghost);
    }

    private Integer findNearestUnknownNode(Ghost ghost, MazeMap maze) {
        Queue<Integer> queue = new ArrayDeque<>();
        Set<Integer> visited = new HashSet<>();

        int start = ghost.getNodeId();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            if (!ghost.getInternalMap().isKnown(current)) {
                return current;
            }

            for (int neighbor : maze.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        return null;
    }

    private Direction chooseRandomValidDirection(Ghost ghost, MazeMap maze) {
        List<Direction> valid = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            Integer next = maze.getNeighborInDirection(ghost.getNodeId(), direction);

            if (next != null) {
                valid.add(direction);
            }
        }

        if (valid.isEmpty()) {
            return ghost.getDirection();
        }

        return valid.get(new Random().nextInt(valid.size()));
    }

    private double scoreTowardTarget(
            MazeMap maze,
            int currentNode,
            int candidateNode,
            int targetNode
    ) {
        int currentDistance = maze.manhattanDistance(currentNode, targetNode);
        int candidateDistance = maze.manhattanDistance(candidateNode, targetNode);

        return currentDistance - candidateDistance;
    }

    private Direction bestDirection(Map<Direction, Double> scores, Ghost ghost) {
        if (scores.isEmpty()) {
            return ghost.getDirection();
        }

        return scores.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(ghost.getDirection());
    }
}