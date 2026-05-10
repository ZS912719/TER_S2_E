package com.pacman.engine.ai.ghosts;

import com.pacman.engine.GameState;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class TrueGhostAI implements GhostAI {

    private static final int PHASING_DURATION = 12;
    private static final int PHASING_COOLDOWN = 100;

    private static final int PACMAN_MEMORY_LIMIT = 80;

    @Override
    public Direction getNextDirection(Ghost ghost, GameState state) {
        updatePhasing(ghost);
        maybeActivatePhasing(ghost, state);

        if (ghost.getLastKnownPacmanNode() != null
                && ghost.getTicksSincePacmanSeen() <= PACMAN_MEMORY_LIMIT) {
            return chasePacmanMemory(ghost, state);
        }

        return explore(ghost, state);
    }

    private void updatePhasing(Ghost ghost) {
        if (ghost.getPhasingDuration() > 0) {
            ghost.setPhasingDuration(ghost.getPhasingDuration() - 1);

            if (ghost.getPhasingDuration() == 0) {
                ghost.setPhasing(false);
                ghost.setPhasingCooldown(PHASING_COOLDOWN);
            }
        } else if (ghost.getPhasingCooldown() > 0) {
            ghost.setPhasingCooldown(ghost.getPhasingCooldown() - 1);
        }
    }

    private void maybeActivatePhasing(Ghost ghost, GameState state) {
        if (ghost.getPhasingCooldown() > 0 || ghost.isPhasing()) {
            return;
        }

        MazeMap maze = state.getMazeMap();
        Integer pacman = ghost.getLastKnownPacmanNode();

        if (pacman != null && ghost.getTicksSincePacmanSeen() <= PACMAN_MEMORY_LIMIT) {
            int distance = maze.manhattanDistance(ghost.getNodeId(), pacman);

            if (distance <= 6 || isWallBlockingDirectPath(ghost, maze, pacman)) {
                activatePhasing(ghost);
            }

            return;
        }

        maybeActivatePhasingForExploration(ghost, maze);
    }

    private void maybeActivatePhasingForExploration(Ghost ghost, MazeMap maze) {
        int validExits = 0;

        for (Direction direction : Direction.values()) {
            Integer next = maze.getNeighborInDirection(ghost.getNodeId(), direction);

            if (next != null) {
                validExits++;
            }
        }

        if (validExits <= 1) {
            activatePhasing(ghost);
        }
    }

    private void activatePhasing(Ghost ghost) {
        ghost.setPhasing(true);
        ghost.setPhasingDuration(PHASING_DURATION);
    }

    private Direction chasePacmanMemory(Ghost ghost, GameState state) {
        MazeMap maze = state.getMazeMap();
        int target = ghost.getLastKnownPacmanNode();

        return chooseBestDirectionTowardTarget(
                ghost,
                maze,
                target,
                true
        );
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
            Integer next = getNextNodeConsideringPhasing(ghost, maze, direction);

            if (next == null) {
                continue;
            }

            double score = 0.0;

            score += scoreTowardTarget(
                    maze,
                    ghost.getNodeId(),
                    next,
                    targetNode
            ) * (aggressive ? 6.0 : 4.0);

            if (!ghost.getInternalMap().isKnown(next)) {
                score += aggressive ? 1.0 : 6.0;
            }

            if (next == ghost.getPreviousNodeId()) {
                score -= 8.0;
            }

            if (ghost.wasRecentlyVisited(next)) {
                score -= 5.0;
            }

            if (direction == ghost.getDirection()) {
                score += 0.7;
            }

            if (ghost.isPhasing() && isWallByGridStep(maze, ghost.getNodeId(), direction)) {
                score += aggressive ? 3.0 : 1.5;
            }

            scores.put(direction, score);
        }

        return bestDirection(scores, ghost);
    }

    private Integer getNextNodeConsideringPhasing(
            Ghost ghost,
            MazeMap maze,
            Direction direction
    ) {
        Integer normalNext = maze.getNeighborInDirection(ghost.getNodeId(), direction);

        if (normalNext != null) {
            return normalNext;
        }

        if (!ghost.isPhasing()) {
            return null;
        }

        int row = maze.getRow(ghost.getNodeId());
        int col = maze.getCol(ghost.getNodeId());

        int nextRow = row;
        int nextCol = col;

        switch (direction) {
            case UP -> nextRow--;
            case DOWN -> nextRow++;
            case LEFT -> nextCol--;
            case RIGHT -> nextCol++;
            default -> {
                return null;
            }
        }

        if (nextRow < 0 || nextRow >= maze.getHeight()) {
            return null;
        }

        if (nextCol < 0 || nextCol >= maze.getWidth()) {
            return null;
        }

        return maze.getNodeId(nextRow, nextCol);
    }

    private boolean isWallByGridStep(MazeMap maze, int node, Direction direction) {
        Integer normalNext = maze.getNeighborInDirection(node, direction);

        if (normalNext != null) {
            return false;
        }

        int row = maze.getRow(node);
        int col = maze.getCol(node);

        return switch (direction) {
            case UP -> row > 0;
            case DOWN -> row < maze.getHeight() - 1;
            case LEFT -> col > 0;
            case RIGHT -> col < maze.getWidth() - 1;
            default -> false;
        };
    }

    private boolean isWallBlockingDirectPath(Ghost ghost, MazeMap maze, int targetNode) {
        int ghostRow = maze.getRow(ghost.getNodeId());
        int ghostCol = maze.getCol(ghost.getNodeId());

        int targetRow = maze.getRow(targetNode);
        int targetCol = maze.getCol(targetNode);

        if (ghostRow == targetRow) {
            Direction direction = targetCol > ghostCol ? Direction.RIGHT : Direction.LEFT;
            return maze.getNeighborInDirection(ghost.getNodeId(), direction) == null;
        }

        if (ghostCol == targetCol) {
            Direction direction = targetRow > ghostRow ? Direction.DOWN : Direction.UP;
            return maze.getNeighborInDirection(ghost.getNodeId(), direction) == null;
        }

        return false;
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
            Integer next = getNextNodeConsideringPhasing(ghost, maze, direction);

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