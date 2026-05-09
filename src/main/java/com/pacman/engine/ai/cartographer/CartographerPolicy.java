package com.pacman.engine.ai.cartographer;

import com.pacman.engine.GameState;
import com.pacman.engine.ai.movement.MovementScoringHelper;
import com.pacman.engine.ai.prediction.PacmanTrajectoryPredictor;
import com.pacman.engine.ai.prediction.SharedPredictors;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class CartographerPolicy {

    private static final int PREDICTION_STEPS = 4;

    private final NeuralExplorationModule explorationModule = new NeuralExplorationModule();
    private final RLDecisionModule rlModule = new RLDecisionModule();
    private final PacmanTrajectoryPredictor predictor =
            SharedPredictors.getPacmanPredictor();

    public Direction chooseDirection(Ghost ghost, GameState state) {
        MazeMap maze = state.getMazeMap();
        int current = ghost.getNodeId();

        List<Direction> possibleDirections = getPossibleDirections(ghost, maze);

        if (possibleDirections.isEmpty()) {
            return ghost.getDirection();
        }

        Integer targetUnknown = findNearestUnknownNode(ghost, maze);
        Optional<Integer> predictedPacmanNode =
                predictor.predictFutureNode(ghost, state, PREDICTION_STEPS);

        Map<Direction, Double> scores = new EnumMap<>(Direction.class);

        for (Direction direction : possibleDirections) {
            Integer nextNode = maze.getNeighborInDirection(current, direction);

            if (nextNode == null) {
                continue;
            }

            double explorationScore =
                    explorationModule.scoreExploration(ghost, state, nextNode);

            double predictionScore =
                    predictedPacmanNode
                            .map(target -> scoreTowardsTarget(maze, current, nextNode, target))
                            .orElse(0.0);

            double rlScore =
                    rlModule.scoreAction(ghost, state, direction);

            double globalExplorationScore =
                    scoreTowardsUnknownTarget(maze, current, nextNode, targetUnknown);

            double personalityNoise =
                    deterministicNoise(ghost, direction) * 0.25;

            double totalScore =
                    0.35 * explorationScore
                            + 0.20 * predictionScore
                            + 0.20 * rlScore
                            + 0.25 * globalExplorationScore
                            + personalityNoise;

            totalScore += MovementScoringHelper.antiOscillationScore(
                    ghost,
                    nextNode,
                    direction
            );

            if (maze.getNeighbors(nextNode).size() <= 2) {
                totalScore -= 0.4;
            }

            scores.put(direction, totalScore);
        }

        return bestDirection(scores, ghost);
    }

    private List<Direction> getPossibleDirections(Ghost ghost, MazeMap maze) {
        List<Direction> directions = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            Integer next = maze.getNeighborInDirection(ghost.getNodeId(), direction);

            if (next != null) {
                directions.add(direction);
            }
        }

        return directions;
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

    private double scoreTowardsUnknownTarget(
            MazeMap maze,
            int currentNode,
            int candidateNode,
            Integer targetUnknown
    ) {
        if (targetUnknown == null) {
            return 0.0;
        }

        return scoreTowardsTarget(maze, currentNode, candidateNode, targetUnknown);
    }

    private double scoreTowardsTarget(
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

    private double deterministicNoise(Ghost ghost, Direction direction) {
        int hash = Objects.hash(System.identityHashCode(ghost), direction);
        return ((hash % 1000) / 1000.0) - 0.5;
    }
}