package com.pacman.generator;

import lombok.Getter;

import java.util.*;

public class MazeGenerator {
    @Getter
    private final int width;
    @Getter
    private final int height;
    @Getter
    private final List<Node> nodes;
    private final UnionFind ufind;

    public record Edge(int u, int v) {
        public Edge {
            if (u > v) {
                int temp = u;
                u = v;
                v = temp;
            }
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(u * 31 + v);
        }
    }

    @Getter
    private final Set<Edge> graphEdges;
    private final List<Edge> allPossibleEdges;

    private boolean[][] finalGrid;
    @Getter
    private int expandedWidth;
    @Getter
    private int expandedHeight;
    @Getter
    private java.util.Map<Integer, java.util.List<Integer>> navigationGraph;
    @Getter
    private final long seed;
    private final java.util.Random random;

    public MazeGenerator(int width, int height) {
        this(width, height, new java.util.Random().nextLong());
    }

    public MazeGenerator(int width, int height, long seed) {
        this.width = width;
        this.height = height;
        this.seed = seed;
        this.random = new Random(seed);
        this.nodes = new ArrayList<>(width * height);

        setupNodes();
        this.ufind = new UnionFind(this.nodes);
        this.graphEdges = new java.util.HashSet<>();
        this.allPossibleEdges = new ArrayList<>();

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width / 2; c++) {
                int current = r * width + c;

                if (c < (width / 2) - 1) {
                    int next = current + 1;
                    if (!nodes.get(current).isProtected() && !nodes.get(next).isProtected()) {
                        allPossibleEdges.add(new Edge(current, next));
                    }
                }
                if (r < height - 1) {
                    int below = current + width;
                    if (!nodes.get(current).isProtected() && !nodes.get(below).isProtected()) {
                        allPossibleEdges.add(new Edge(current, below));
                    }
                }
            }
        }
        preseedGraph();
        create_maze();
        applyHorizontalSymmetry();
        ensureFullConnectivity();
        buildFinalGrid();
        buildNavigationGraph();
    }

    private void setupNodes() {
        int midY = height / 2;
        int midX = width / 2;

        int houseTop = midY - 1;
        int houseLeft = midX - 2;
        int houseRight = midX + 1;

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                int id = r * width + c;

                boolean protectedZone = (r >= houseTop-1 && r <= midY+2 && c >= houseLeft && c <= houseRight);

                if (c == midX && (r == houseTop - 1 || r == midY + 2)) {
                    protectedZone = false;
                }

                nodes.add(new Node(id, protectedZone));
            }
        }
    }

    private void addEdge(int u, int v) {
        if (u < 0 || v < 0 || u == v) return;
        int x1 = u % width;
        int y1 = u / width;
        int x2 = v % width;
        int y2 = v / width;
        int dist = Math.abs(x1 - x2) + Math.abs(y1 - y2);
        boolean isWarpEdge = (y1 == y2 && Math.abs(x1 - x2) == width - 1);
        if (dist != 1 && !isWarpEdge) return;

        graphEdges.add(new Edge(u, v));
        ufind.union(u, v);
    }

    public void create_maze() {
        Collections.shuffle(allPossibleEdges, random);

        for (Edge edge : allPossibleEdges) {
            if (nodes.get(edge.u()).isProtected() || nodes.get(edge.v()).isProtected()) continue;
            if (ufind.union(edge.u, edge.v)) {
                addEdge(edge.u, edge.v);
            }
        }

        fillDeadEnds();

    }

    private void fillDeadEnds() {
        boolean hasDeadEnds = true;

        while (hasDeadEnds) {
            hasDeadEnds = false;

            for (int r = 0; r < height; r++) {
                for (int c = 0; c < width / 2; c++) {
                    int i = r * width + c;
                    if (nodes.get(i).isProtected()) continue;

                    if (getDegree(i) == 1) {
                        addRandomNeighborConnection(i);
                        hasDeadEnds = true;
                    }
                }
            }
        }
    }

    long getDegree(int node) {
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

        Collections.shuffle(neighbors, random);

        for (int neighbor : neighbors) {
            if (!nodes.get(neighbor).isProtected() && !nodes.get(node).isProtected()) {
                Edge potentialEdge = new Edge(node, neighbor);

                if (!graphEdges.contains(potentialEdge)) {
                    addEdge(node, neighbor);
                    return;
                }
            }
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
            if (nodes.get(u).isProtected() || nodes.get(v).isProtected()) {
                continue;
            }

            if (ufind.find_root(u) != ufind.find_root(v)) {
                addEdge(u, v);
            } else if (random.nextDouble() < 0.4) {
                addEdge(u, v);
            }
        }
    }

    public String exportToJson() {


        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"seed\": ").append(seed).append(",\n");
        json.append("  \"size\": {\"width\": ").append(expandedWidth).append(", \"height\": ").append(expandedHeight).append("},\n");
        json.append("  \"nodes\": [\n");

        for (int r = 0; r < expandedHeight; r++) {
            for (int c = 0; c < expandedWidth; c++) {
                int nodeId = r * expandedWidth + c;
                boolean isWall = !finalGrid[r][c];
                json.append("    {\"id\": ").append(nodeId)
                        .append(", \"x\": ").append(c)
                        .append(", \"y\": ").append(r)
                        .append(", \"isWall\": ").append(isWall).append("}");

                if (r < expandedHeight - 1 || c < expandedWidth - 1) json.append(",");
                json.append("\n");
            }
        }
        json.append("  ],\n");

        json.append("  \"edges\": [\n");
        List<String> edgeStrings = new ArrayList<>();

        for (int r = 0; r < expandedHeight; r++) {
            for (int c = 0; c < expandedWidth; c++) {
                if (!finalGrid[r][c]) continue;

                int currentId = r * expandedWidth + c;

                if (c < expandedWidth - 1 && finalGrid[r][c + 1]) {
                    int rightId = r * expandedWidth + (c + 1);
                    edgeStrings.add("    [" + currentId + ", " + rightId + "]");
                }
                if (r < expandedHeight - 1 && finalGrid[r + 1][c]) {
                    int downId = (r + 1) * expandedWidth + c;
                    edgeStrings.add("    [" + currentId + ", " + downId + "]");
                }
            }
        }

        int corridorY = expandedHeight / 2;
        int leftWarpId = corridorY * expandedWidth;
        int rightWarpId = corridorY * expandedWidth + (expandedWidth - 1);
        edgeStrings.add("    [" + leftWarpId + ", " + rightWarpId + "]");

        json.append(String.join(",\n", edgeStrings));
        json.append("\n  ]\n");
        json.append("}");

        return json.toString();
    }

    private void buildFinalGrid() {
        this.expandedWidth = width * 2 + 1;
        this.expandedHeight = height * 2 + 1;
        this.finalGrid = new boolean[expandedHeight][expandedWidth];

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                int node = r * width + c;
                if (getDegree(node) > 0) {
                    finalGrid[r * 2 + 1][c * 2 + 1] = true;
                }
            }
        }

        for (Edge e : graphEdges) {
            int r1 = e.u / width;
            int c1 = e.u % width;
            int r2 = e.v / width;
            int c2 = e.v % width;

            int tileR = r1 * 2 + 1;
            int tileC = c1 * 2 + 1;

            if (r1 == r2) {
                if (Math.abs(c1 - c2) > 1) continue;
                finalGrid[tileR][Math.min(c1, c2) * 2 + 2] = true;
            } else if (c1 == c2) {
                finalGrid[Math.min(r1, r2) * 2 + 2][tileC] = true;
            }
        }

        int centerX = expandedWidth / 2;
        int centerY = expandedHeight / 2;


        for (int r = centerY - 1; r <= centerY + 1; r++) {
            for (int c = centerX - 3; c <= centerX + 3; c++) {
                finalGrid[r][c] = true;
                graphEdges.add(new Edge(c, r));
            }
        }
        /*
        for (int c = centerX - 4; c <= centerX + 4; c++) {
            finalGrid[centerY - 2][c] = false;
            finalGrid[centerY + 2][c] = false;
        }
*/

        for (int c = centerX - 5; c <= centerX + 5; c++) {
            finalGrid[centerY - 3][c] = true;
            finalGrid[centerY + 3][c] = true;
            graphEdges.add(new Edge(c, centerY - 3));
            graphEdges.add(new Edge(c, centerY + 3));
        }


        for (int c = 0; c < centerX - 5; c++) {
            finalGrid[centerY][c] = true;
            graphEdges.add(new Edge(c, centerY));
        }
        for (int c = centerX + 6; c < expandedWidth; c++) {
            finalGrid[centerY][c] = true;
            graphEdges.add(new Edge(c, centerY));
        }


        int offset = 1;

        int topY1 = centerY - 4;

        while (topY1 > 0 && !finalGrid[topY1][centerX - offset]) {
            finalGrid[topY1][centerX - offset] = true;
            graphEdges.add(new Edge(centerX - offset, topY1));
            topY1--;
        }

        int topY2 = centerY - 4;
        while (topY2 > 0 && !finalGrid[topY2][centerX + offset]) {
            finalGrid[topY2][centerX + offset] = true;
            graphEdges.add(new Edge(centerX + offset, topY2));
            topY2--;
        }

        int bottomY1 = centerY + 4;
        while (bottomY1 < expandedHeight - 1 && !finalGrid[bottomY1][centerX - offset]) {
            finalGrid[bottomY1][centerX - offset] = true;
            graphEdges.add(new Edge(centerX - offset, bottomY1));
            bottomY1++;
        }

        int bottomY2 = centerY + 4;
        while (bottomY2 < expandedHeight - 1 && !finalGrid[bottomY2][centerX + offset]) {
            finalGrid[bottomY2][centerX + offset] = true;
            graphEdges.add(new Edge(centerX + offset, bottomY2));
            bottomY2++;
        }
    }

    private void buildNavigationGraph() {
        this.navigationGraph = new java.util.HashMap<>();

        for (int y = 0; y < expandedHeight; y++) {
            for (int x = 0; x < expandedWidth; x++) {
                if (!finalGrid[y][x]) continue;

                int nodeId = y * expandedWidth + x;
                java.util.List<Integer> neighbors = new java.util.ArrayList<>();

                if (y > 0 && finalGrid[y - 1][x]) {
                    neighbors.add((y - 1) * expandedWidth + x);
                }

                if (y < expandedHeight - 1 && finalGrid[y + 1][x]) {
                    neighbors.add((y + 1) * expandedWidth + x);
                }

                if (x > 0 && finalGrid[y][x - 1]) {
                    neighbors.add(y * expandedWidth + (x - 1));
                } else if (x == 0 && finalGrid[y][expandedWidth - 1]) {
                    neighbors.add(y * expandedWidth + (expandedWidth - 1));
                }

                if (x < expandedWidth - 1 && finalGrid[y][x + 1]) {
                    neighbors.add(y * expandedWidth + (x + 1));
                } else if (x == expandedWidth - 1 && finalGrid[y][0]) {
                    neighbors.add(y * expandedWidth);
                }

                navigationGraph.put(nodeId, neighbors);
            }
        }
    }

    private void preseedGraph() {
        int midY = height / 2;
        int midX = width / 2;

        int houseTop = midY - 1;
        int houseLeft = midX - 2;
        int houseRight = midX + 1;

        int ringTop = houseTop - 2;
        int ringBottom = midY + 3;
        int ringLeft = houseLeft - 1;
        int ringRight = houseRight + 1;

        for (int c = ringLeft; c < ringRight; c++) {
            addEdge(ringTop * width + c, ringTop * width + c + 1);
            addEdge(ringBottom * width + c, ringBottom * width + c + 1);
        }
        for (int r = ringTop; r < ringBottom; r++) {
            addEdge(r * width + ringLeft, (r + 1) * width + ringLeft);
            addEdge(r * width + ringRight, (r + 1) * width + ringRight);
        }

        addEdge(midY * width, midY * width + (width - 1));

    }
}