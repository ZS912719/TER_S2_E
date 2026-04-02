package com.pacman.generator;

import lombok.Getter;

import java.util.*;

public class MazeGenerator {
    @Getter
    Maze maze;
    int height;
    int width;
    List<Node> nodes;
    Set<Edge> edges;
    UnionFind unionFind;

    @Getter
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

    public MazeGenerator(Maze maze, long seed) {
        this.maze = maze;
        this.height = maze.getHeight();
        this.width = maze.getWidth();
        this.nodes = maze.getNodes();
        this.unionFind = maze.getUnionFind();
        this.edges = maze.getEdges();

        this.seed = seed;
        this.random = new Random(seed);

        preseedGraph();
        createMaze();
        applyHorizontalSymmetry();
        ensureFullConnectivity();
        buildFinalGrid();
        buildNavigationGraph();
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
            makeWall(ringTop * width + c, ringTop * width + c + 1);
            makeWall(ringBottom * width + c, ringBottom * width + c + 1);
        }
        for (int r = ringTop; r < ringBottom; r++) {
            makeWall(r * width + ringLeft, (r + 1) * width + ringLeft);
            makeWall(r * width + ringRight, (r + 1) * width + ringRight);
        }

        makeWall(midY * width, midY * width + (width - 1));

    }

    private void makeWall(int u, int v) {
        if (u < 0 || v < 0 || u == v) return;
        int x1 = u % width;
        int y1 = u / width;
        int x2 = v % width;
        int y2 = v / width;
        int dist = Math.abs(x1 - x2) + Math.abs(y1 - y2); //Manhattan distance : neighbors
        boolean isWarpEdge = (y1 == y2 && Math.abs(x1 - x2) == width - 1);
        if (dist == 1 || isWarpEdge) {
            maze.addEdge(new Edge(u, v));
            maze.getUnionFind().union(u, v);
        }

    }

    public void createMaze() {
        List<Edge> allPossibleEdges = this.maze.getAllPossibleEdges();
        Collections.shuffle(allPossibleEdges, random);

        for (Edge edge : allPossibleEdges) {
            if (nodes.get(edge.u()).isProtected() || nodes.get(edge.v()).isProtected()) continue;
            if (unionFind.union(edge.u(), edge.v())) {
                makeWall(edge.u(), edge.v());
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
                    if (nodes.get(i).isProtected()) continue; // if isProtected, skip node

                    if (maze.getDegreeOfNode(i) == 1) {
                        addRandomNeighborConnection(i);
                        hasDeadEnds = true;
                    }
                }
            }
        }
    }

    private void addRandomNeighborConnection(int node) {
        int r = node / width;
        int c = node % width;

        List<Integer> neighbors = new ArrayList<>();
        if (r > 0) neighbors.add(node - width); // neighbor on the top
        if (r < height - 1) neighbors.add(node + width); // neighbor below
        if (c > 0) neighbors.add(node - 1); // left neighbor
        if (c < width - 1) neighbors.add(node + 1); //right neighbor

        Collections.shuffle(neighbors, random);

        for (int neighbor : neighbors) {
            if (!nodes.get(neighbor).isProtected() && !nodes.get(node).isProtected()) {
                Edge potentialEdge = new Edge(node, neighbor); // potential edge if two ends are not protected

                if (!edges.contains(potentialEdge)) {
                    makeWall(node, neighbor);
                    return;
                }
            }
        }
    }

    private void applyHorizontalSymmetry() {
        Set<Edge> mirroredEdges = new HashSet<>();
        for (Edge edge : edges) {
            int uMirror = getMirrorIndex(edge.u());
            int vMirror = getMirrorIndex(edge.v());
            mirroredEdges.add(new Edge(uMirror, vMirror));
        }
        for (Edge edge : mirroredEdges) {
            makeWall(edge.u(), edge.v());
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
            if (unionFind.find_root(u) != unionFind.find_root(v)) {
                makeWall(u, v);
            } else if (random.nextDouble() < 0.4) {
                makeWall(u, v);
            }
        }
    }

    private void buildFinalGrid() {
        this.expandedWidth = width * 2 + 1;
        this.expandedHeight = height * 2 + 1;
        this.finalGrid = new boolean[expandedHeight][expandedWidth];

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                int node = r * width + c;
                if (maze.getDegreeOfNode(node) > 0) {
                    finalGrid[r * 2 + 1][c * 2 + 1] = true;
                }
            }
        }

        for (Edge e : edges) {
            int r1 = e.u() / width;
            int c1 = e.u() % width;
            int r2 = e.v() / width;
            int c2 = e.v() % width;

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
            }
        }

        for (int c = centerX - 5; c <= centerX + 5; c++) {
            finalGrid[centerY - 3][c] = true;
            finalGrid[centerY + 3][c] = true;
        }

        for (int c = 0; c < centerX - 5; c++) {
            finalGrid[centerY][c] = true;
        }
        for (int c = centerX + 6; c < expandedWidth; c++) {
            finalGrid[centerY][c] = true;
        }

        int offset = 1;
        int topY1 = centerY - 4;

        while (topY1 > 0 && !finalGrid[topY1][centerX - offset]) {
            finalGrid[topY1][centerX - offset] = true;
            topY1--;
        }

        int topY2 = centerY - 4;
        while (topY2 > 0 && !finalGrid[topY2][centerX + offset]) {
            finalGrid[topY2][centerX + offset] = true;
            topY2--;
        }

        int bottomY1 = centerY + 4;
        while (bottomY1 < expandedHeight - 1 && !finalGrid[bottomY1][centerX - offset]) {
            finalGrid[bottomY1][centerX - offset] = true;
            bottomY1++;
        }

        int bottomY2 = centerY + 4;
        while (bottomY2 < expandedHeight - 1 && !finalGrid[bottomY2][centerX + offset]) {
            finalGrid[bottomY2][centerX + offset] = true;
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
}