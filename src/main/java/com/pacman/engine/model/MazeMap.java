package com.pacman.engine.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pacman.generator.MazeGenerator;
import com.pacman.generator.Node;
import lombok.*;
import lombok.extern.jackson.Jacksonized;
import java.util.Collections;

import java.util.*;

@Getter
@Setter
@Builder
@Jacksonized
public class MazeMap {
    @Getter
    private int width;
    @Getter
    private int height;
    public Map<Integer, List<Integer>> navigationGraph = new HashMap<>();

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class RawMazeData {
        public Map<String, Integer> size;
        public List<List<Integer>> edges;
        public List<Object> nodes;


        public RawMazeData() {}
    }

    public MazeMap(int width, int height, Map<Integer, List<Integer>> navigationGraph) {
        this.width = width;
        this.height = height;
        this.navigationGraph = navigationGraph;
    }

    public MazeMap(String json) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        RawMazeData raw = mapper.readValue(json, RawMazeData.class);

        this.width = raw.size.get("width");
        this.height = raw.size.get("height");

        for (List<Integer> edge : raw.edges) {
            int u = edge.get(0);
            int v = edge.get(1);

            this.navigationGraph.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
            this.navigationGraph.computeIfAbsent(v, k -> new ArrayList<>()).add(u);
        }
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
            case UP -> {
                if (row == 0) return null;
                target = getNodeId(row - 1, col);
            }
            case DOWN -> {
                if (row == height - 1) return null;
                target = getNodeId(row + 1, col);
            }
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

    public List<Integer> getNeighbors(int nodeId) {
        return navigationGraph.getOrDefault(nodeId, Collections.emptyList());
    }

    public TileType getTileType(int nodeId) {
        return isValidNode(nodeId) ? TileType.PATH : TileType.WALL;
    }

    public int manhattanDistance(int a, int b) {
        return Math.abs(getRow(a) - getRow(b)) + Math.abs(getCol(a) - getCol(b));
    }
    public boolean isNavigable(int nodeId) {
               return navigationGraph.containsKey(nodeId);
           }
}

