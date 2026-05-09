package com.pacman.engine.ai.pacman;

import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.GameState;
import com.pacman.engine.model.MazeMap;

import java.util.*;
import java.util.stream.Collectors;

public class StrategicLurerPacmanAI implements PacmanAI {

    private enum State { CHARGING, COMMIT, ATTACK, COOLDOWN }

    private State currentState = State.CHARGING;
    private final ExplorerLogic explorerLogic = new ExplorerLogic();

    private int cooldownTimer = 0;
    private static final int COOLDOWN_DURATION = 20;
    private static final int LURE_RADIUS = 10;

    @Override
    public Direction getNextDirection(Pacman pacman, GameState gameState) {
        updateState(gameState);

        switch (currentState) {
            case ATTACK:
                return doAttack(pacman, gameState);
            case COOLDOWN:
                return doCooldown(pacman, gameState);
            case COMMIT:
                return doCommit(pacman, gameState);
            case CHARGING:
            default:
                return doCharging(pacman, gameState);
        }
    }

    private void updateState(GameState gameState) {
        switch (currentState) {
            case CHARGING:
                if (shouldCommit(gameState)) {
                    currentState = State.COMMIT;
                }
                break;
            case COMMIT:
                if (gameState.areGhostsEdible()) {
                    currentState = State.ATTACK;
                }
                break;
            case ATTACK:
                if (!gameState.areGhostsEdible()) {
                    currentState = State.COOLDOWN;
                    cooldownTimer = COOLDOWN_DURATION;
                }
                break;
            case COOLDOWN:
                cooldownTimer--;
                if (cooldownTimer <= 0) {
                    currentState = State.CHARGING;
                }
                break;
        }
    }

    private boolean shouldCommit(GameState gameState) {
        // Use known power pellets from explorerLogic
        if (explorerLogic.getKnownPowerPellets().isEmpty()) return false;

        int pacmanNode = gameState.getPacman().getNodeId();
        Optional<Integer> closestPowerPellet = explorerLogic.getKnownPowerPellets().stream()
                .min(Comparator.comparingInt(pp -> calculateDistance(pacmanNode, pp, gameState.getMazeMap())));

        if (closestPowerPellet.isEmpty()) return false;

        // Ghosts are only a factor if they are not edible (i.e., Pac-Man is not powered up) and are known
        long ghostsInLureRadius = 0;
        if (!gameState.areGhostsEdible()) {
            ghostsInLureRadius = explorerLogic.getKnownGhostLocations().values().stream()
                    .filter(g -> calculateDistance(g.getNodeId(), closestPowerPellet.get(), gameState.getMazeMap()) < LURE_RADIUS)
                    .count();
        }

        // Commit if at least 2 ghosts are close to the power pellet
        // Also, ensure the power pellet is actually visible/known to Pac-Man
        return ghostsInLureRadius >= 2 && explorerLogic.getKnownPowerPellets().contains(closestPowerPellet.get());
    }

    private Direction doCharging(Pacman pacman, GameState gameState) {
        int startNode = pacman.getNodeId();
        MazeMap maze = gameState.getMazeMap();

        explorerLogic.updateMemory(startNode, maze, gameState); // Update memory first

        // If ghosts are not edible, they are threats. Flee from them.
        List<Ghost> threats = explorerLogic.findVisibleThreats(startNode, gameState, maze);

        if (!threats.isEmpty()) {
            Direction bestDirection = null;
            int maxSafetyDistance = -1;
            for (int neighborNode : gameState.getMazeMap().getNeighbors(startNode)) {
                int minDistanceToGhost = threats.stream().mapToInt(g -> calculateDistance(neighborNode, g.getNodeId(), gameState.getMazeMap())).min().orElse(Integer.MAX_VALUE);
                if (minDistanceToGhost > maxSafetyDistance) {
                    maxSafetyDistance = minDistanceToGhost;
                    bestDirection = getDirectionToNode(startNode, neighborNode, gameState.getMazeMap().getWidth());
                }
            }
            return bestDirection != null ? bestDirection : pacman.getDirection();
        }

        // If safe, use explorer logic to find known pellets or unexplored areas.
        int nextNode = explorerLogic.findNextStep(startNode, maze);
        if (nextNode == -1) {
            return pacman.getDirection();
        }
        return getDirectionToNode(startNode, nextNode, maze.getWidth());
    }

    private Direction doCommit(Pacman pacman, GameState gameState) {
        // Go for the closest power pellet
        int pacmanNode = pacman.getNodeId();
        Optional<Integer> target = explorerLogic.getKnownPowerPellets().stream()
                .min(Comparator.comparingInt(pp -> calculateDistance(pacmanNode, pp, gameState.getMazeMap())));

        if (target.isEmpty()) { // Should not happen if commit condition is met
            currentState = State.CHARGING;
            return pacman.getDirection();
        }
        return findPathToTarget(pacmanNode, target.get(), gameState.getMazeMap());
    }

    private Direction doAttack(Pacman pacman, GameState gameState) {
        // Go for the closest frightened ghost
        // In the ATTACK state, we know ghosts are edible, so all are potential targets.
        int pacmanNode = pacman.getNodeId();
        Optional<Integer> target = explorerLogic.getKnownGhostLocations().values().stream()
                .map(Ghost::getNodeId)
                .min(Comparator.comparingInt(gn -> calculateDistance(pacmanNode, gn, gameState.getMazeMap())));

        if (target.isEmpty()) { // All frightened ghosts eaten or out of range
            currentState = State.CHARGING;
            return pacman.getDirection();
        }
        return findPathToTarget(pacmanNode, target.get(), gameState.getMazeMap());
    }

    private Direction doCooldown(Pacman pacman, GameState gameState) {
        // Pure flee logic
        return doCharging(pacman, gameState);
    }

    private Direction findPathToTarget(int startNode, int targetNode, MazeMap maze) {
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
                return getDirectionToNode(startNode, step, maze.getWidth());
            }
            for (int neighbor : maze.getNeighbors(current)) {
                if (!cameFrom.containsKey(neighbor)) {
                    cameFrom.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        return Direction.UP; // Fallback
    }

    // --- Utility Methods (Copied) ---
    private int calculateDistance(int start, int end, MazeMap maze) {
        if (start == end) return 0;
        Queue<int[]> queue = new LinkedList<>(Collections.singleton(new int[]{start, 0}));
        Set<Integer> visited = new HashSet<>(Collections.singleton(start));
        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            if (current[0] == end) return current[1];

            for (int neighbor : maze.getNeighbors(current[0])) {
                if (visited.add(neighbor)) queue.add(new int[]{neighbor, current[1] + 1});
            }
        }
        return Integer.MAX_VALUE;
    }

    private Direction getDirectionToNode(int from, int to, int width) {
        if (to == from - 1) return Direction.LEFT;
        if (to == from + 1) return Direction.RIGHT;
        if (to == from - width) return Direction.UP;
        if (to == from + width) return Direction.DOWN;
        if (from % width == 0 && to == from + width - 1) return Direction.LEFT;
        if (from % width == width - 1 && to == from - (width - 1)) return Direction.RIGHT;
        return null;
    }
}