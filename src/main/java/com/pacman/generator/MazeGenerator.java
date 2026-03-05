package com.pacman.generator;

import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.stream.Collectors;

public class MazeGenerator {
    @Setter
    @Getter
    private int width;

    @Getter
    private int height;

    private UnionFind ufind;

    public record Edge(int u, int v) {
        //NOTE: u is the start and v is the end? In form of (r * width + c) ?
        @Override
        public boolean equals(Object o) {
            //TODO: check this function
            if (this == o) return true;
            if (!(o instanceof Edge edge)) return false;
            return (u == edge.u && v == edge.v) || (u == edge.v && v == edge.u); //TODO: (request notice) should it be u == o.u && v == o.v etc. ?
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(Math.min(u, v) * 31 + Math.max(u, v));
        }
    }

    private final Set<Edge> graphEdges;

    private final List<Edge> allPossibleEdges;

    public MazeGenerator(int width, int height) {
        this.width = width;
        this.height = height;
        this.ufind = new UnionFind(width * height);
        this.graphEdges = new java.util.HashSet<>();
        this.allPossibleEdges = new ArrayList<>();

        prepareGhostHouse();

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width / 2; c++) {
                int current = r * width + c;

                if (c < (width / 2)) {
                    int next = current + 1;
                    if (!isProtectedZone(current) && !isProtectedZone(next)) {
                        allPossibleEdges.add(new Edge(current, next)); //add a horizontal wall if current and next positions are not in ghost house
                    }
                }
                if (r < height - 1) {
                    int below = current + width;
                    if (!isProtectedZone(current) && !isProtectedZone(below)) {
                        allPossibleEdges.add(new Edge(current, below)); //add vertical wall
                    }
                }
            }
        }
    }

    /*
    this function adds walls
     */
    private void addEdge(int u, int v) {
        if (u < 0 || v < 0 || u == v) return;
        int x1 = u % width;
        int y1 = u / width;
        int x2 = v % width;
        int y2 = v / width;

        int dist = Math.abs(x1 - x2) + Math.abs(y1 - y2);
        if (dist != 1) return; // I really think this can be improved

        graphEdges.add(new Edge(u, v));
        ufind.union(u, v);
    }

    public void create_maze() {
        Collections.shuffle(allPossibleEdges);

        for (Edge edge : allPossibleEdges) {
            if (isProtectedZone(edge.u) || isProtectedZone(edge.v)) continue;
            if (ufind.union(edge.u, edge.v)) {
                addEdge(edge.u, edge.v);
            }
        }

        fillDeadEnds();

    }

    private void fillDeadEnds() {
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width / 2; c++) {
                int i = r * width + c;
                if (isProtectedZone(i)) continue;

                if (getDegree(i) == 1) {
                    addRandomNeighborConnection(i);
                }
            }
        }
    }

    private long getDegree(int node) {
        return graphEdges.stream().filter(e -> e.u == node || e.v == node).count();
    }

    private void addRandomNeighborConnection(int node) {
        int r = node / width;
        int c = node % width;

        List<Integer> neighbors = new ArrayList<>();
        if (r > 0) neighbors.add(node - width);
        if (r < height - 1) neighbors.add(node + width);
        if (c > 0) neighbors.add(node - 1);
        if (c < width - 1) neighbors.add(node + 1);

        Collections.shuffle(neighbors);

        for (int neighbor : neighbors) {
            if (!isProtectedZone(neighbor)) {
                Edge potentialEdge = new Edge(node, neighbor);
                if (!graphEdges.contains(potentialEdge)) {
                    addEdge(node, neighbor);
                    return;
                }
            }
        }
    }

    private void prepareGhostHouse() {
        int midY = height / 2;
        int midX = width / 2;
        int top = midY - 2;
        int bottom = midY + 1;
        int left = midX - 2;
        int right = midX + 2;
        // this creates a 4*5 rectangle in the center as the ghost house

        for (int r = midY - 1; r <= midY; r++) {
            for (int c = midX - 1; c <= midX + 1; c++) {
                int current = r * width + c;
                if (c < midX + 1) addEdge(current, current + 1);
                if (r < midY) addEdge(current, current + width);
            }
        }


        for (int c = left; c < right; c++) {
            addEdge(top * width + c, top * width + c + 1);
            addEdge(bottom * width + c, bottom * width + c + 1);
        }

        for (int r = top; r < bottom; r++) {
            addEdge(r * width + left, (r + 1) * width + left);
            addEdge(r * width + right, (r + 1) * width + right);
        }

        for (int c = left - 1; c >= 0; c--) {
            addEdge((midY) * width + c, (midY) * width + c + 1);
        }

        for (int c = right; c % width != width - 1; c++) {
            addEdge((midY) * width + c, (midY) * width + c + 1);
        }

    }

    private void applyHorizontalSymmetry() {
        Set<Edge> mirroredEdges = new HashSet<>();
        for (Edge edge : graphEdges) {
            int uMirror = getMirrorIndex(edge.u);
            int vMirror = getMirrorIndex(edge.v);
            mirroredEdges.add(new Edge(uMirror, vMirror));
        }
        for (Edge edge : mirroredEdges) {
            addEdge(edge.u, edge.v);
        }
    }

    private int getMirrorIndex(int index) {
        int r = index / width;
        int c = index % width;
        return r * width + (width - 1 - c);
    }

    private void ensureFullConnectivity() {
        int midLeft = (width / 2) - 1;
        int midRight = width / 2;

        for (int r = 0; r < height; r++) {
            int u = r * width + midLeft;
            int v = r * width + midRight;

            if (r == (height / 2) - 1) {
                addEdge(u, v);
                continue;
            }

            if (!isProtectedZone(u) && !isProtectedZone(v)) {
                if (ufind.find_root(u) != ufind.find_root(v)) {
                    addEdge(u, v);
                }
            }
        }
    }

    public String exportToJson() {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"size\": {\"width\": ").append(width).append(", \"height\": ").append(height).append("},\n");
        json.append("  \"edges\": [\n");

        String edgeData = graphEdges.stream()
                .map(e -> "    [" + e.u + ", " + e.v + "]")
                .collect(Collectors.joining(",\n"));

        json.append(edgeData);
        json.append("\n  ]\n");
        json.append("}");
        return json.toString();
    }

    /*
    This function is to test if the current position is in the center protected zone (ghost house).
     */
    private boolean isProtectedZone(int index) {
        //NOTE: index is (r * width + c) where r starts by 0
        int r = index / width;
        int c = index % width;
        int midY = height / 2;
        int midX = width / 2;
        int top = midY - 2;
        int bottom = midY + 1;
        int left = midX - 2;
        int right = midX + 2;

        if (r >= top && r <= bottom && c >= left && c <= right) {
            return true;
        }

        if (r == midY - 1) return true; //midY - 1 > top so why bother??
        return false;
    }

}