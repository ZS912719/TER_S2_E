package com.pacman.engine.ai.pacman;

import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.GameState;
import com.pacman.engine.model.MazeMap;

import java.util.*;
import java.util.stream.Collectors;

public class SurvivalPacmanAI implements PacmanAI {

    private final ExplorerLogic explorerLogic = new ExplorerLogic();
    private int fleeTimer = 0;
    private static final int FLEE_DURATION = 15;
    private final List<Ghost> lastKnownThreats = new ArrayList<>();

    @Override
    public Direction getNextDirection(Pacman pacman, GameState gameState) {
        int startNode = pacman.getNodeId();
        MazeMap maze = gameState.getMazeMap();

        // Manage the AI's fear timer and memory of threats
        if (fleeTimer > 0) {
            fleeTimer--;
        } else {
            lastKnownThreats.clear(); // Forget about old threats when not scared anymore
        }

        // Check for currently visible threats
        List<Ghost> visibleThreats;
        if (gameState.areGhostsEdible()) {
            visibleThreats = new ArrayList<>();
            fleeTimer = 0; // Not scared anymore if we can eat them
            lastKnownThreats.clear();
        } else {
            visibleThreats = explorerLogic.findVisibleThreats(startNode, gameState, maze);
        }

        // If we see a ghost, update our memory and reset the fear timer
        if (!visibleThreats.isEmpty()) {
            fleeTimer = FLEE_DURATION;
            lastKnownThreats.clear();
            lastKnownThreats.addAll(visibleThreats);
        }

        // --- Decision Making ---
        // If we are currently in "flee mode" (timer is active)
        if (fleeTimer > 0) {
            // Run away from the last known location of the threats
            Direction bestFleeDirection = null;
            int maxSafetyScore = -1;

            // Find the closest ghost and the direction towards it from Pac-Man's current node
            Optional<Ghost> closestThreat = lastKnownThreats.stream()
                .min(Comparator.comparingInt(g -> calculateDistance(startNode, g.getNodeId(), maze)));

            Direction directionTowardsClosestThreat = null;
            if (closestThreat.isPresent()) {
                int ghostNode = closestThreat.get().getNodeId();
                int firstStepTowardsGhost = findFirstStepToTargetNode(startNode, ghostNode, maze);
                if (firstStepTowardsGhost != -1) {
                    directionTowardsClosestThreat = getDirectionToNode(startNode, firstStepTowardsGhost, maze.getWidth());
                }
            }

            for (int neighborNode : maze.getNeighbors(startNode)) {
                Direction currentMoveDirection = getDirectionToNode(startNode, neighborNode, maze.getWidth());
                if (currentMoveDirection == null) continue; // Should not happen for valid neighbors

                int minDistanceToGhost = Integer.MAX_VALUE;
                for (Ghost ghost : lastKnownThreats) {
                    int distance = calculateDistance(neighborNode, ghost.getNodeId(), maze);
                    minDistanceToGhost = Math.min(minDistanceToGhost, distance);
                }

                int currentScore = minDistanceToGhost;

                // Apply penalty for moving towards the closest ghost
                if (directionTowardsClosestThreat != null && currentMoveDirection == directionTowardsClosestThreat) {
                    currentScore -= 100; // Large penalty to strongly discourage moving towards
                }
                // Apply bonus for moving in the opposite direction
                if (directionTowardsClosestThreat != null && currentMoveDirection == directionTowardsClosestThreat.getOpposite()) {
                    currentScore += 50; // Bonus for turning around
                }

                if (currentScore > maxSafetyScore) {
                    maxSafetyScore = currentScore;
                    bestFleeDirection = currentMoveDirection;
                }
            }
            return bestFleeDirection != null ? bestFleeDirection : pacman.getDirection();
        } else {
            explorerLogic.updateMemory(startNode, maze, gameState);
            int nextNode = explorerLogic.findNextStep(startNode, maze);
            if (nextNode == -1) {
                return pacman.getDirection();
            }
            return getDirectionToNode(startNode, nextNode, maze.getWidth());
        }
    }

    private int calculateDistance(int start, int end, MazeMap maze) {
        if (start == end) return 0;

        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{start, 0});
        Set<Integer> visited = new HashSet<>(Collections.singleton(start));

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int currentNode = current[0];
            int currentDist = current[1];

            if (currentNode == end) {
                return currentDist;
            }

            for (int neighbor : maze.getNeighbors(currentNode)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(new int[]{neighbor, currentDist + 1});
                }
            }
        }
        return Integer.MAX_VALUE;
    }

    private Direction getDirectionToNode(int from, int to, int width) {
        if (to == from - 1) return Direction.LEFT;
        if (to == from + 1) return Direction.RIGHT;
        if (to == from - width) return Direction.UP;
        if (to == from + width) return Direction.DOWN;

        boolean isAtLeftEdge = from % width == 0;
        boolean isAtRightEdge = from % width == width - 1;

        if (isAtLeftEdge && to == from + width - 1) return Direction.LEFT;
        if (isAtRightEdge && to == from - (width - 1)) return Direction.RIGHT;

        return null;
    }

    private int findFirstStepToTargetNode(int startNode, int targetNode, MazeMap maze) {
        Queue<Integer> queue = new LinkedList<>();
        Map<Integer, Integer> cameFrom = new HashMap<>();
        queue.add(startNode);
        cameFrom.put(startNode, null);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            if (current == targetNode) {
                int step = current;
                while (cameFrom.get(step) != null && cameFrom.get(step) != startNode) {
                    step = cameFrom.get(step);
                }
                return step; // This is the node ID of the first step on the path
            }
            for (int neighbor : maze.getNeighbors(current)) {
                if (!cameFrom.containsKey(neighbor)) {
                    cameFrom.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        return -1; // No path found
    }

}