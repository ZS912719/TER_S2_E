package maze_generator;

import java.util.ArrayList;
import java.util.Collections;

public class maze_generator {
    private int width;
    private int height;
    private unionFind ufind;
    private ArrayList<Mur> walls;
    private int[] grid;

    private static final int MUR_N = 1;
    private static final int MUR_S = 2;
    private static final int MUR_W = 4;
    private static final int MUR_E = 8;

    record Mur(int c1, int c2) {}

    public maze_generator(int width, int height) {
        this.width = width;
        this.height = height;
        this.ufind = new unionFind(width * height);
        this.walls = new ArrayList<>();
        this.grid = new int[width * height];

        for (int i = 0; i < width * height; i++) {
            grid[i] = MUR_N | MUR_S | MUR_W | MUR_E;
        }

        for (int i = 0; i < width * height; i++) {
            if ((i % width) < (width - 1)) {
                walls.add(new Mur(i, i + 1));
            }
            if ((i / width) < (height - 1)) {
                walls.add(new Mur(i, i + width));
            }
        }
        create_maze();
    }

    public void create_maze() {
        Collections.shuffle(walls);

        for (Mur wall : walls) {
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
                    if ((grid[idx] & MUR_N) != 0) wallCount++;
                    if ((grid[idx] & MUR_S) != 0) wallCount++;
                    if ((grid[idx] & MUR_W) != 0) wallCount++;
                    if ((grid[idx] & MUR_E) != 0) wallCount++;

                    if (wallCount >= 3) {
                        if (r > 0 && (grid[idx] & MUR_N) != 0) delete_wall(r, c, r - 1, c);
                        else if (r < height - 1 && (grid[idx] & MUR_S) != 0) delete_wall(r, c, r + 1, c);
                        else if (c > 0 && (grid[idx] & MUR_W) != 0) delete_wall(r, c, r, c - 1);
                        else if (c < width - 1 && (grid[idx] & MUR_E) != 0) delete_wall(r, c, r, c + 1);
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
                grid[idx1] &= ~MUR_E;
                grid[idx2] &= ~MUR_W;
            } else {
                grid[idx1] &= ~MUR_W;
                grid[idx2] &= ~MUR_E;
            }
        } else {
            if (r1 < r2) {
                grid[idx1] &= ~MUR_S;
                grid[idx2] &= ~MUR_N;
            } else {
                grid[idx1] &= ~MUR_N;
                grid[idx2] &= ~MUR_S;
            }
        }
    }
}