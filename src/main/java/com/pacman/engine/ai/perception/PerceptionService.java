package com.pacman.engine.ai.perception;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.MazeMap;
import com.pacman.engine.model.TileType;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class PerceptionService {

    private final int visionRadius;

    public PerceptionService(int visionRadius) {
        this.visionRadius = visionRadius;
    }

    public void computePerception(Ghost ghost, GameState state) {
        MazeMap maze = state.getMazeMap();

        int ghostNode = ghost.getNodeId();
        int pacmanNode = state.getPacman().getNodeId();

        Set<Integer> visibleNodes = getVisibleNodes(ghostNode, maze);

        updateInternalMap(ghost, maze, visibleNodes);

        Optional<Integer> visiblePacmanNode =
                hasDirectLineOfSight(maze, ghostNode, pacmanNode)
                        ? Optional.of(pacmanNode)
                        : Optional.empty();

        if (visiblePacmanNode.isPresent()) {
            ghost.setLastKnownPacmanNode(visiblePacmanNode.get());
            ghost.setTicksSincePacmanSeen(0);
        } else if (ghost.getTicksSincePacmanSeen() < Integer.MAX_VALUE) {
            ghost.setTicksSincePacmanSeen(ghost.getTicksSincePacmanSeen() + 1);
        }
    }

    private Set<Integer> getVisibleNodes(int startNode, MazeMap maze) {
        Set<Integer> visible = new HashSet<>();

        collectLocalVision(startNode, maze, visionRadius, visible);
        collectStraightLineVision(startNode, maze, visible);

        return visible;
    }

    private void collectLocalVision(
            int currentNode,
            MazeMap maze,
            int remainingDepth,
            Set<Integer> visible
    ) {
        if (remainingDepth < 0 || visible.contains(currentNode)) {
            return;
        }

        visible.add(currentNode);

        for (int neighbor : maze.getNeighbors(currentNode)) {
            collectLocalVision(neighbor, maze, remainingDepth - 1, visible);
        }
    }

    private void collectStraightLineVision(
            int startNode,
            MazeMap maze,
            Set<Integer> visible
    ) {
        visible.add(startNode);

        collectLineInDelta(startNode, maze, -1, 0, visible); // haut
        collectLineInDelta(startNode, maze, 1, 0, visible);  // bas
        collectLineInDelta(startNode, maze, 0, -1, visible); // gauche
        collectLineInDelta(startNode, maze, 0, 1, visible);  // droite
    }

    private void collectLineInDelta(
            int startNode,
            MazeMap maze,
            int dRow,
            int dCol,
            Set<Integer> visible
    ) {
        int row = maze.getRow(startNode);
        int col = maze.getCol(startNode);
        int currentNode = startNode;

        while (true) {
            int nextRow = row + dRow;
            int nextCol = col + dCol;

            if (nextRow < 0 || nextRow >= maze.getHeight()) {
                break;
            }

            if (nextCol < 0 || nextCol >= maze.getWidth()) {
                break;
            }

            int nextNode = maze.getNodeId(nextRow, nextCol);

            if (!maze.areConnected(currentNode, nextNode)) {
                break;
            }

            visible.add(nextNode);

            row = nextRow;
            col = nextCol;
            currentNode = nextNode;
        }
    }

    private boolean hasDirectLineOfSight(
            MazeMap maze,
            int fromNode,
            int toNode
    ) {
        int fromRow = maze.getRow(fromNode);
        int fromCol = maze.getCol(fromNode);

        int toRow = maze.getRow(toNode);
        int toCol = maze.getCol(toNode);

        if (fromRow == toRow) {
            return hasHorizontalLineOfSight(maze, fromNode, toNode);
        }

        if (fromCol == toCol) {
            return hasVerticalLineOfSight(maze, fromNode, toNode);
        }

        return false;
    }

    private boolean hasHorizontalLineOfSight(
            MazeMap maze,
            int fromNode,
            int toNode
    ) {
        int row = maze.getRow(fromNode);
        int fromCol = maze.getCol(fromNode);
        int toCol = maze.getCol(toNode);

        int step = Integer.compare(toCol, fromCol);

        int currentCol = fromCol;
        int currentNode = fromNode;

        while (currentCol != toCol) {
            int nextCol = currentCol + step;
            int nextNode = maze.getNodeId(row, nextCol);

            if (!maze.areConnected(currentNode, nextNode)) {
                return false;
            }

            currentCol = nextCol;
            currentNode = nextNode;
        }

        return true;
    }

    private boolean hasVerticalLineOfSight(
            MazeMap maze,
            int fromNode,
            int toNode
    ) {
        int col = maze.getCol(fromNode);
        int fromRow = maze.getRow(fromNode);
        int toRow = maze.getRow(toNode);

        int step = Integer.compare(toRow, fromRow);

        int currentRow = fromRow;
        int currentNode = fromNode;

        while (currentRow != toRow) {
            int nextRow = currentRow + step;
            int nextNode = maze.getNodeId(nextRow, col);

            if (!maze.areConnected(currentNode, nextNode)) {
                return false;
            }

            currentRow = nextRow;
            currentNode = nextNode;
        }

        return true;
    }

    private void updateInternalMap(
            Ghost ghost,
            MazeMap maze,
            Set<Integer> visibleNodes
    ) {
        for (Integer node : visibleNodes) {
            TileType tileType = maze.isValidNode(node)
                    ? TileType.PATH
                    : TileType.WALL;

            ghost.getInternalMap().discover(node, tileType);
        }
    }
}