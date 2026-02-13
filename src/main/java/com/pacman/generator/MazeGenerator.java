package com.pacman.generator;

import java.util.ArrayList;
import java.util.Collections;

public class MazeGenerator {
    private int width;
    private int height;
    private UnionFind ufind;
    private ArrayList<Wall> walls;
    private int[] grid;

    private static final int WALL_N = 1;
    private static final int WALL_S = 2;
    private static final int WALL_W = 4;
    private static final int WALL_E = 8;

    record Wall(int c1, int c2) {}


    public MazeGenerator(int width, int height) {
        this.width = width;
        this.height = height;
        this.ufind = new UnionFind(width * height);
        this.walls = new ArrayList<>();
        this.grid = new int[width * height];

        for (int i = 0; i < width * height; i++) {
            grid[i] = WALL_N | WALL_S | WALL_W | WALL_E;
        }

        prepareGhostHouse();

        for (int i = 0; i < width * height; i++) {
            int column = i % width;
            if (column < (width / 2)) { 
                if (column < (width / 2 - 1)) walls.add(new Wall(i, i + 1)); 
                if ((i / width) < (height - 1)) walls.add(new Wall(i, i + width)); 
            }
        }
        create_maze();
        applyHorizontalSymmetry();
        connectSymmetryAxis();
        ufind.union(width * (height/2), width * (height/2) + 1);
    }

    public void create_maze() {
        Collections.shuffle(walls);

        for (Wall wall : walls) {
            if (isProtectedZone(wall.c1) || isProtectedZone(wall.c2)) continue;
            if (ufind.union(wall.c1, wall.c2)) {
                delete_wall(wall.c1 / width, wall.c1 % width, wall.c2 / width, wall.c2 % width);
            }
        }

        boolean deadEnds = true;
        while (deadEnds) {
            deadEnds = false;
            for (int r = 0; r < height; r++) {
                for (int c = 0; c < width; c++) {
                    int idx = r * width + c;
                    int wallCount = 0;
                    if ((grid[idx] & WALL_N) != 0) wallCount++;
                    if ((grid[idx] & WALL_S) != 0) wallCount++;
                    if ((grid[idx] & WALL_W) != 0) wallCount++;
                    if ((grid[idx] & WALL_E) != 0) wallCount++;

                    if (wallCount >= 3) {
                        if (r > 0 && (grid[idx] & WALL_N) != 0) delete_wall(r, c, r - 1, c);
                        else if (r < height - 1 && (grid[idx] & WALL_S) != 0) delete_wall(r, c, r + 1, c);
                        else if (c > 0 && (grid[idx] & WALL_W) != 0) delete_wall(r, c, r, c - 1);
                        else if (c < width - 1 && (grid[idx] & WALL_E) != 0) delete_wall(r, c, r, c + 1);
                        deadEnds = true;
                    }
                }
            }
        }
    }

    public void delete_wall(int r1, int c1, int r2, int c2) {
        int idx1 = r1 * width + c1;
        int idx2 = r2 * width + c2;

        if (r1 == r2) {
            if (c1 < c2) {
                grid[idx1] &= ~WALL_E;
                grid[idx2] &= ~WALL_W;
            } else {
                grid[idx1] &= ~WALL_W;
                grid[idx2] &= ~WALL_E;
            }
        } else {
            if (r1 < r2) {
                grid[idx1] &= ~WALL_S;
                grid[idx2] &= ~WALL_N;
            } else {
                grid[idx1] &= ~WALL_N;
                grid[idx2] &= ~WALL_S;
            }
        }
    
    }

    private void prepareGhostHouse() {
        int midY = height / 2;
        int midX = width / 2;

        for (int r = midY - 2; r <= midY; r++) {
            for (int c = midX - 2; c <= midX; c++) {
                int current = r * width + c;
                
            
                if (c < midX) {
                    delete_wall(r, c, r, c + 1);
                    ufind.union(current, r * width + (c + 1));
                }
                if (r < midY) {
                    delete_wall(r, c, r + 1, c);
                    ufind.union(current, (r + 1) * width + c);
                }
            }
        }

        for (int c = midX-4; c >=0; c--) {
            delete_wall(midY-1, c, midY-1, c + 1);
            ufind.union((midY-1) * width + c, (midY-1) * width + (c + 1));
        }



    }

    private void applyHorizontalSymmetry() {
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width / 2; c++) {
                int sourceIdx = r * width + c;
                int targetIdx = r * width + (width - 1 - c);
                
                int val = grid[sourceIdx];
                int mirroredVal = val;
                
                mirroredVal &= ~(WALL_W | WALL_E); 
                if ((val & WALL_W) != 0) mirroredVal |= WALL_E;
                if ((val & WALL_E) != 0) mirroredVal |= WALL_W;
                
                grid[targetIdx] = mirroredVal;
            }
        }
    }

    public String exportToJson() {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"size\": {\"width\": ").append(width).append(", \"height\": ").append(height).append("},\n");
        json.append("  \"edges\": [\n");

        boolean first = true;
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                int idx = r * width + c;
                int val = grid[idx];

                if (c < width - 1 && (val & WALL_E) == 0) {
                    if (!first) json.append(",\n");
                    json.append("    [").append(idx).append(", ").append(idx + 1).append("]");
                    first = false;
                }

                if (r < height - 1 && (val & WALL_S) == 0) {
                    if (!first) json.append(",\n");
                    json.append("    [").append(idx).append(", ").append(idx + width).append("]");
                    first = false;
                }
            }
        }

        json.append("\n  ]\n");
        json.append("}");
        return json.toString();
    }

    private boolean isProtectedZone(int index) {
        int r = index / width;
        int c = index % width;
        int midY = height / 2;
        int midX = width / 2;

        if (r == midY && c < 3) return true;

        if (r >= midY - 2 && r <= midY + 2 && c >= midX - 4 && c <= midX) return true;

        return false;
    }

    public void printMaze() {
    for (int r = 0; r < height; r++) {
        StringBuilder rowTop = new StringBuilder();
        StringBuilder rowMid = new StringBuilder();

        for (int c = 0; c < width; c++) {
            int val = grid[r * width + c];

            rowTop.append("#");
            rowTop.append((val & WALL_N) != 0 ? "##" : "  ");

            rowMid.append((val & WALL_W) != 0 ? "#" : " ");
            rowMid.append("  ");
        }
        rowTop.append("#");
        rowMid.append("#");

        System.out.println(rowTop);
        System.out.println(rowMid);
    }
    System.out.println("#".repeat(width * 3 + 1));
}

private void connectSymmetryAxis() {
    int midX = width / 2 - 1;
    ArrayList<Integer> rows = new ArrayList<>();
    for (int r = 0; r < height; r++) rows.add(r);
    
    Collections.shuffle(rows);

    int connections = height / 2; 
    for (int i = 0; i < connections; i++) {
        int r = rows.get(i);
        delete_wall(r, midX, r, midX + 1);
        ufind.union(r * width + (midX+1), r * width + midX);
    }
}


public String exportToDot() {
    StringBuilder dot = new StringBuilder();
    dot.append("graph Maze {\n");
    dot.append("  rankdir=LR;\n"); 
    dot.append("  node [shape=point];\n"); 
    dot.append("  edge [penwidth=2, color=blue];\n");

    for (int r = 0; r < height; r++) {
        for (int c = 0; c < width; c++) {
            int idx = r * width + c;
            int val = grid[idx];

            if (c < width - 1 && (val & WALL_E) == 0) {
                dot.append("  ").append(idx).append(" -- ").append(idx + 1).append(";\n");
            }
            
            if (r < height - 1 && (val & WALL_S) == 0) {
                dot.append("  ").append(idx).append(" -- ").append(idx + width).append(";\n");
            }
        }
    }

    dot.append("}");
    return dot.toString();
}
}