package com.pacman.generator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class MazeGenerator {
    private final int width;
    private final int height;
    private final List<Node> nodes;
    private final UnionFind ufind;

    public record Edge(int u, int v){
        @Override
        public int hashCode() {
           return Integer.hashCode(Math.min(u, v) * 31 + Math.max(u, v));
        }
    }

    private final Set<Edge> graphEdges;
    private final List<Edge> allPossibleEdges;

    private int ghX, ghY, ghWidth, ghHeight;
    public MazeGenerator(int width, int height) {
        this.width = width;
        this.height = height;
        this.nodes = new ArrayList<>(width*height);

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
        /*
        this.ghWidth = 3;
        this.ghHeight = 2;
        this.ghX = (width - ghWidth) / 2;
        this.ghY = (height - ghHeight) / 2;
        //prepareGhostHouse();

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width / 2; c++) {
                int current = r * width + c;
                
                if (c < (width / 2)-1) {
                    int next = current + 1;
                    if (!isProtectedZone(current) && !isProtectedZone(next)) {
                        allPossibleEdges.add(new Edge(current, next));
                    }
                }
                if (r < height - 1) {
                    int below = current + width;
                    if (!isProtectedZone(current) && !isProtectedZone(below)) {
                        allPossibleEdges.add(new Edge(current, below));
                    }
                }
            }
        }

        */
        create_maze();
        applyHorizontalSymmetry();
        ensureFullConnectivity();
    }

    private void setupNodes() {
        int midY = height / 2;
        int midX = width / 2;

        int houseTop = midY - 1;
        int houseBottom = midY;
        int houseLeft = midX - 2;
        int houseRight = midX + 1;

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                int id = r * width + c;

                boolean protectedZone = (r >= houseTop-1 && r <= houseBottom+2 && c >= houseLeft && c <= houseRight);

                nodes.add(new Node(id,protectedZone));
            }
        }
    }

    private void addEdge(int u, int v){
        if (u<0 || v<0 || u==v) return;
        int x1 = u % width;
        int y1 = u / width;
        int x2 = v % width;
        int y2 = v / width;

        int dist = Math.abs(x1 - x2) + Math.abs(y1 - y2);
        if (dist != 1) return; 

        graphEdges.add(new Edge(u, v));
        ufind.union(u, v);
    }

    public void create_maze() {
        Collections.shuffle(allPossibleEdges);

        for (Edge edge : allPossibleEdges) {
            if (nodes.get(edge.u()).isProtected() || nodes.get(edge.v()).isProtected()) continue;
            if (ufind.union(edge.u, edge.v)) {
                addEdge(edge.u, edge.v);
            }
        }

        fillDeadEnds();
        
    }

    private void fillDeadEnds(){
        for (int r = 0; r < height; r++) {
        for (int c = 0; c < width / 2; c++) {
            int i = r * width + c;
            if (nodes.get(i).isProtected()) continue;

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
            if(!nodes.get(neighbor).isProtected()&& !nodes.get(node).isProtected()){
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

        int top = midY - 1;
        int bottom = midY;
        int left = midX - 1;
        int right = midX + 1;

        for (int r = top; r <= bottom; r++) {
            for (int c = left; c <= right; c++) {
                int current = r * width + c;
                if (c < right) addEdge(current, current + 1);
                if (r < bottom) addEdge(current, current + width);
            }
        }

        int ringTop = top - 1;
        int ringBottom = bottom + 1;
        int ringLeft = left - 1;
        int ringRight = right + 1;

        for (int c = ringLeft; c < ringRight; c++) {
            addEdge(ringTop * width + c, ringTop * width + c + 1);
            addEdge(ringBottom * width + c, ringBottom * width + c + 1);
        }
        for (int r = ringTop; r < ringBottom; r++) {
            addEdge(r * width + ringLeft, (r + 1) * width + ringLeft);
            addEdge(r * width + ringRight, (r + 1) * width + ringRight);
        }

        for (int c = 0; c < ringLeft; c++) {
            addEdge(ringTop * width + c, ringTop * width + c + 1);
            addEdge(ringBottom * width + c, ringBottom * width + c + 1);
        }

        for (int c = ringRight; c < width - 1; c++) {
            addEdge(ringTop * width + c, ringTop * width + c + 1);
            addEdge(ringBottom * width + c, ringBottom * width + c + 1);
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
            if (nodes.get(u).isProtected() || nodes.get(v).isProtected() ) {
                continue;
            }

            if (ufind.find_root(u) != ufind.find_root(v)) {
                addEdge(u, v);
            } else if (Math.random() < 0.4) {
                addEdge(u, v);
            }
        }
    }

    public String exportToJson() {
        int expandedWidth = width * 2 + 1;
        int expandedHeight = height * 2 + 1;
        boolean[][] isPath = new boolean[expandedHeight][expandedWidth];

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                int node = r * width + c;
                if (getDegree(node) > 0) {
                    isPath[r * 2 + 1][c * 2 + 1] = true;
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
                isPath[tileR][Math.min(c1, c2) * 2 + 2] = true;
            } else if (c1 == c2) {
                isPath[Math.min(r1, r2) * 2 + 2][tileC] = true;
            }
        }

        int centerX = expandedWidth / 2;
        int centerY = expandedHeight / 2;

        for (int r = centerY - 1; r <= centerY + 1; r++) {
            for (int c = centerX - 3; c <= centerX + 3; c++) {
                isPath[r][c] = true;
            }
        }

        for (int c = centerX - 4; c <= centerX + 4; c++) {
            isPath[centerY - 2][c] = false;
            isPath[centerY + 2][c] = false;
        }
        for (int r = centerY - 2; r <= centerY + 2; r++) {
            isPath[r][centerX - 4] = false;
            isPath[r][centerX + 4] = false;
        }

        for (int c = centerX - 5; c <= centerX + 5; c++) {
            isPath[centerY - 3][c] = true;
            isPath[centerY + 3][c] = true;
        }
        for (int r = centerY - 3; r <= centerY + 3; r++) {
            isPath[r][centerX - 5] = true;
            isPath[r][centerX + 5] = true;
        }

        for (int c = 0; c < centerX - 5; c++) {
            isPath[centerY][c] = true;
        }
        for (int c = centerX + 6; c < expandedWidth; c++) {
            isPath[centerY][c] = true;
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"size\": {\"width\": ").append(expandedWidth).append(", \"height\": ").append(expandedHeight).append("},\n");
        json.append("  \"nodes\": [\n");

        for (int r = 0; r < expandedHeight; r++) {
            for (int c = 0; c < expandedWidth; c++) {
                int nodeId = r * expandedWidth + c;
                boolean isWall = !isPath[r][c];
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
                if (!isPath[r][c]) continue;

                int currentId = r * expandedWidth + c;

                if (c < expandedWidth - 1 && isPath[r][c + 1]) {
                    int rightId = r * expandedWidth + (c + 1);
                    edgeStrings.add("    [" + currentId + ", " + rightId + "]");
                }
                if (r < expandedHeight - 1 && isPath[r + 1][c]) {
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
    /*
    private boolean isProtectedZone(int index) {
        int r = index / width;
        int c = index % width;
        int midY = height / 2;
        int midX = width / 2;

        int top = midY - 1;
        int bottom = midY;
        int left = midX - 2;
        int right = midX + 1;

        return (r >= top && r <= bottom && c >= left && c <= right);
    }

    private void applyTilemapOverride(boolean[][] isPath, int expandedWidth, int expandedHeight) {
        int centerX = expandedWidth / 2;
        int centerY = expandedHeight / 2;

        int tileHouseLeft = centerX - 3;
        int tileHouseRight = centerX + 3;
        int tileHouseTop = centerY - 1;
        int tileHouseBottom = centerY + 1;

        int tileWallLeft = tileHouseLeft - 1;
        int tileWallRight = tileHouseRight + 1;
        int tileWallTop = tileHouseTop - 1;
        int tileWallBottom = tileHouseBottom + 1;

        int tileRingLeft = tileWallLeft - 1;
        int tileRingRight = tileWallRight + 1;
        int tileRingTop = tileWallTop - 1;
        int tileRingBottom = tileWallBottom + 1;

        for (int r = tileHouseTop; r <= tileHouseBottom; r++) {
            for (int c = tileHouseLeft; c <= tileHouseRight; c++) {
                isPath[r][c] = true;
            }
        }

        for (int c = tileWallLeft; c <= tileWallRight; c++) {
            isPath[tileWallTop][c] = false;
            isPath[tileWallBottom][c] = false;
        }
        for (int r = tileWallTop; r <= tileWallBottom; r++) {
            isPath[r][tileWallLeft] = false;
            isPath[r][tileWallRight] = false;
        }

        for (int c = tileRingLeft; c <= tileRingRight; c++) {
            isPath[tileRingTop][c] = true;
            isPath[tileRingBottom][c] = true;
        }
        for (int r = tileRingTop; r <= tileRingBottom; r++) {
            isPath[r][tileRingLeft] = true;
            isPath[r][tileRingRight] = true;
        }

        int corridorY = tileHouseTop+1;

        for (int c = 0; c < tileRingLeft; c++) {
            isPath[corridorY][c] = true;
        }
        for (int c = tileRingRight + 1; c < expandedWidth; c++) {
            isPath[corridorY][c] = true;
        }
    }*/
}