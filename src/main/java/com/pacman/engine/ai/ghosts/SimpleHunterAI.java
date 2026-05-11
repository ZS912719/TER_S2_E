package com.pacman.engine.ai.ghosts;


import com.pacman.engine.GameState;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.ai.movement.GhostMovementHelper;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class SimpleHunterAI implements GhostAI {

    private static final int MAX_VISIBLE_TRAIL_LOOKBACK = 6;
    private final Random random = new Random();

    @Override
    public Direction getNextDirection(Ghost ghost, GameState state) {

        // 1) Ghost house exit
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

        MazeMap map = state.getMazeMap();
        int ghostNode = ghost.getNodeId();
        int pacmanNode = state.getPacman().getNodeId();

        // 2) MAXIMUM PRIORITY: Pac-Man directly visible
        if (isTraceVisibleInCorridor(ghostNode, pacmanNode, map)) {
            ghost.clearTrackedTrail();

            Integer nextStep = findNextStepBFS(ghostNode, pacmanNode, map);
            if (nextStep != null) {
                return GhostMovementHelper.calculateDirection(
                        ghostNode,
                        nextStep,
                        map,
                        ghost.getDirection()
                );
            }
        }

        // 3) Otherwise, we try to leave a visible trace
        acquireVisibleTrail(ghost, state, map);

        // 4) If the ghost has a memorized trail, it follows it.
        if (ghost.hasTrackedTrail()) {
            Integer target = ghost.peekTrackedTarget();

            if (target != null) {

                // reached → we move on to the next one
                if (ghostNode == target) {
                    ghost.consumeTrackedTarget();
                    target = ghost.peekTrackedTarget();
                }

                if (target != null) {
                    Integer nextStep = findNextStepBFS(ghostNode, target, map);

                    if (nextStep != null) {
                        return GhostMovementHelper.calculateDirection(
                                ghostNode,
                                nextStep,
                                map,
                                ghost.getDirection()
                        );
                    } else {
                        // unusable track
                        ghost.clearTrackedTrail();
                    }
                } else {
                    // no more traces
                    ghost.clearTrackedTrail();
                }
            }
        }

        // 5) Fallback : random but fluid
        return GhostMovementHelper.getSmoothedRandomDirection(ghost, state, random);
    }

    /**
     * ghost seek for a recent trace of Pac-Man.
     * only takes a small glimpse of the last traces.
     */
    private void acquireVisibleTrail(Ghost ghost, GameState state, MazeMap map) {
        List<Integer> trail = state.getPacmanTrail();
        if (trail.isEmpty()) return;

        int startIndex = Math.max(0, trail.size() - MAX_VISIBLE_TRAIL_LOOKBACK);

        for (int i = startIndex; i < trail.size(); i++) {
            int trailNode = trail.get(i);

            if (trailNode == ghost.getNodeId()) continue;

            if (isTraceVisibleInCorridor(ghost.getNodeId(), trailNode, map)) {
                ghost.clearTrackedTrail();

                for (int j = i; j < trail.size(); j++) {
                    ghost.rememberTrailNode(trail.get(j));
                }
                return;
            }
        }
    }

    /**
     * Visible if :
     * - same row or same column
     * - no wall between them
     */
    private boolean isTraceVisibleInCorridor(int from, int to, MazeMap map) {
        int fromRow = map.getRow(from);
        int fromCol = map.getCol(from);
        int toRow = map.getRow(to);
        int toCol = map.getCol(to);

        // same row
        if (fromRow == toRow) {
            Direction dir = chooseHorizontalDirection(fromCol, toCol, map.getWidth());
            Integer current = from;

            while (current != null && current != to) {
                current = map.getNeighborInDirection(current, dir);
            }

            return current != null && current == to;
        }

        // same column
        if (fromCol == toCol) {
            Direction dir = (toRow > fromRow) ? Direction.DOWN : Direction.UP;
            Integer current = from;

            while (current != null && current != to) {
                current = map.getNeighborInDirection(current, dir);
            }

            return current != null && current == to;
        }

        return false;
    }

    /**
     * Choose horizontal direction (with or without wrap).
     */
    private Direction chooseHorizontalDirection(int fromCol, int toCol, int width) {
        int rightDist = (toCol - fromCol + width) % width;
        int leftDist = (fromCol - toCol + width) % width;

        return (rightDist < leftDist) ? Direction.RIGHT : Direction.LEFT;
    }

    /**
     * BFS : return the first step from start to target.
     */
    private Integer findNextStepBFS(int start, int target, MazeMap map) {
        Queue<Integer> queue = new ArrayDeque<>();
        Map<Integer, Integer> parent = new HashMap<>();
        Set<Integer> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            if (current == target) break;

            for (Integer neighbor : map.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        if (!visited.contains(target)) return null;

        int current = target;
        while (parent.containsKey(current) && parent.get(current) != start) {
            current = parent.get(current);
        }

        return current;
    }
}