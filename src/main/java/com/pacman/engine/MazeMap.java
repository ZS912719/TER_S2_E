package com.pacman.engine;

import com.pacman.generator.MazeGenerator;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class MazeMap {
    private final int width;
    private final int height;
    private final Map<Integer, List<Integer>> navigationGraph;

    public MazeMap(int width, int height, Map<Integer, List<Integer>> navigationGraph) {
        this.width = width;
        this.height = height;
        this.navigationGraph = navigationGraph;
    }

    public static MazeMap fromGenerator(MazeGenerator generator) {
        return new MazeMap(
                generator.getExpandedWidth(),
                generator.getExpandedHeight(),
                generator.getNavigationGraph()
        );
    }

    public boolean isValidNode(int nodeId) {
        return navigationGraph.containsKey(nodeId);
    }

    public List<Integer> getNeighbors(int nodeId) {
        return navigationGraph.getOrDefault(nodeId, Collections.emptyList());
    }

    public boolean areConnected(int a, int b) {
        return navigationGraph.containsKey(a) && navigationGraph.get(a).contains(b);
    }

    public int getRow(int nodeId) {
        return nodeId / width;
    }

    public int getCol(int nodeId) {
        return nodeId % width;
    }

    public int getNodeId(int row, int col) {
        return row * width + col;
    }

    public Integer getNeighborInDirection(int nodeId, Direction direction) {
        if (!isValidNode(nodeId)) return null;

        int row = getRow(nodeId);
        int col = getCol(nodeId);

        int target;
        switch (direction) {
            case UP -> target = getNodeId(row - 1, col);
            case DOWN -> target = getNodeId(row + 1, col);
            case LEFT -> {
                if (col == 0) {
                    target = getNodeId(row, width - 1); // warp
                } else {
                    target = getNodeId(row, col - 1);
                }
            }
            case RIGHT -> {
                if (col == width - 1) {
                    target = getNodeId(row, 0); // warp
                } else {
                    target = getNodeId(row, col + 1);
                }
            }
            default -> {
                return null;
            }
        }

        return areConnected(nodeId, target) ? target : null;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}