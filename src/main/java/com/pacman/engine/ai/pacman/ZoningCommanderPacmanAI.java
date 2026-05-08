package com.pacman.engine.ai.pacman;

import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.GameState;
import com.pacman.engine.model.MazeMap;

import java.util.*;
import java.util.stream.Collectors;

public class ZoningCommanderPacmanAI implements PacmanAI {

    private final ExplorerLogic explorerLogic = new ExplorerLogic();
    private int fleeTimer = 0;
    private static final int FLEE_DURATION = 15;
    private final List<Ghost> lastKnownThreats = new ArrayList<>();

    private enum Zone { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, UNKNOWN }
    private Zone currentZone = Zone.UNKNOWN;

    @Override
    public Direction getNextDirection(Pacman pacman, GameState gameState) {
        int startNode = pacman.getNodeId();
        MazeMap maze = gameState.getMazeMap();

        // --- Survival Logic ---
        if (fleeTimer > 0) fleeTimer--;
        else lastKnownThreats.clear();

        List<Ghost> visibleThreats;
        if (gameState.areGhostsEdible()) {
            visibleThreats = new ArrayList<>();
            fleeTimer = 0;
            lastKnownThreats.clear();
        } else {
            visibleThreats = explorerLogic.findVisibleThreats(startNode, gameState, maze);
        }

        if (!visibleThreats.isEmpty()) {
            fleeTimer = FLEE_DURATION;
            lastKnownThreats.clear();
            lastKnownThreats.addAll(visibleThreats);
        }

        if (fleeTimer > 0) {
            return fleeFromThreats(startNode, maze, pacman.getDirection());
        }

        // --- Zoning Logic ---
        explorerLogic.updateMemory(startNode, maze, gameState);

        // Determine current zone if we don't have one
        if (currentZone == Zone.UNKNOWN) {
            currentZone = getZoneForNode(startNode, maze);
        }

        // Check if the current zone is clear
        Set<Integer> pelletsInZone = getKnownPelletsInZone(currentZone, maze);
        if (pelletsInZone.isEmpty()) {
            // If zone is clear, find a new one
            currentZone = findNextBestZone(startNode, maze);
            if (currentZone == Zone.UNKNOWN) { // All zones are clear
                return pacman.getDirection();
            }
        }

        // Find the next step towards a pellet or unexplored node within the current zone
        int nextNode = findNextStepInZone(startNode, currentZone, maze);
        if (nextNode == -1) {
            return pacman.getDirection();
        }
        return getDirectionToNode(startNode, nextNode, maze.getWidth());
    }

    private Direction fleeFromThreats(int startNode, MazeMap maze, Direction currentDirection) {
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
                currentScore -= 100; // Large penalty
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
        return bestFleeDirection != null ? bestFleeDirection : currentDirection;
    }

    private int findNextStepInZone(int startNode, Zone zone, MazeMap maze) {
        // This is a modified version of ExplorerLogic's findNextStep
        Queue<Integer> queue = new LinkedList<>();
        Map<Integer, Integer> cameFrom = new HashMap<>();
        queue.add(startNode);
        cameFrom.put(startNode, null);

        Set<Integer> pelletsInZone = getKnownPelletsInZone(zone, maze);
        List<Integer> pathToClosestUnvisitedInZone = null;

        while (!queue.isEmpty()) {
            int current = queue.poll();

            // Priority 1: Find a known pellet within the current zone
            if (pelletsInZone.contains(current)) {
                return reconstructFirstStep(startNode, current, cameFrom);
            }

            // Priority 2: Find the closest unexplored node within the zone
            if (pathToClosestUnvisitedInZone == null && !explorerLogic.getVisitedNodes().contains(current)) {
                pathToClosestUnvisitedInZone = new ArrayList<>();
                Integer step = current;
                while(step != null) {
                    pathToClosestUnvisitedInZone.add(0, step);
                    step = cameFrom.get(step);
                }
            }

            for (int neighbor : maze.getNeighbors(current)) {
                if (!cameFrom.containsKey(neighbor) && getZoneForNode(neighbor, maze) == zone) {
                    cameFrom.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        // If we found a path to an unexplored node in the zone, take the first step.
        if (pathToClosestUnvisitedInZone != null && pathToClosestUnvisitedInZone.size() > 1) {
            return pathToClosestUnvisitedInZone.get(1);
        }

        // No known pellets and no unexplored nodes in this zone.
        return -1;
    }

    private Zone findNextBestZone(int startNode, MazeMap maze) {
        return Arrays.stream(Zone.values())
                .filter(z -> z != Zone.UNKNOWN)
                .filter(z -> !getKnownPelletsInZone(z, maze).isEmpty())
                .findFirst()
                .orElse(Zone.UNKNOWN);
    }

    private Set<Integer> getKnownPelletsInZone(Zone zone, MazeMap maze) {

        return explorerLogic.getKnownPellets().stream()
                                .filter(pelletNode -> getZoneForNode(pelletNode, maze) == zone)
                              .collect(Collectors.toSet());    }

    private Zone getZoneForNode(int nodeId, MazeMap maze) {
        int width = maze.getWidth();
        int height = maze.getHeight();
        int x = nodeId % width;
        int y = nodeId / width;

        if (y < height / 2) {
            return x < width / 2 ? Zone.TOP_LEFT : Zone.TOP_RIGHT;
        } else {
            return x < width / 2 ? Zone.BOTTOM_LEFT : Zone.BOTTOM_RIGHT;
        }
    }

    private int reconstructFirstStep(int start, int end, Map<Integer, Integer> cameFrom) {
        int step = end;
        while (cameFrom.get(step) != null && cameFrom.get(step) != start) {
            step = cameFrom.get(step);
        }
        return step;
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

    // --- Utility Methods (Copied from SurvivalPacmanAI) ---

    private int calculateDistance(int start, int end, MazeMap maze) {
        if (start == end) return 0;
        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{start, 0});
        Set<Integer> visited = new HashSet<>(Collections.singleton(start));
        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int currentNode = current[0];
            int currentDist = current[1];
            if (currentNode == end) return currentDist;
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


}
