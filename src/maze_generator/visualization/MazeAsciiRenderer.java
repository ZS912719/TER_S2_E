package maze_generator.visualization;

import java.util.*;

public class MazeAsciiRenderer {
    public static String renderFromEdges(int width, int height, List<int[]> edges) {
        //int H2 = 2 * height + 1;
        //int W2 = 2 * width + 1;

        char[][] grid = new char[height][width];

        // initialize with walls
        for (int r = 0; r < height; r++) {
            Arrays.fill(grid[r], '#');
        }

        // nodes
        /*
        for (int id = 0; id < width * height; id++) {
            int r = id / width;
            int c = id % width;
            grid[2 * r + 1][2 * c + 1] = 'o';  // noeud
        }*/

        // edges
        for (int[] e : edges) {
            int a = e[0], b = e[1];

            int ra = a / width, ca = a % width;
            int rb = b / width, cb = b % width;
            /*
            int R1 = 2 * ra + 1, C1 = 2 * ca + 1;
            int R2 = 2 * rb + 1, C2 = 2 * cb + 1;

            int midR = (R1 + R2) / 2;
            int midC = (C1 + C2) / 2;

            if (R1 == R2) {
                grid[midR][midC] = '-'; // horizontal edge
            } else {
                grid[midR][midC] = '|'; // vertical edge
            }*/
            grid[ra][ca] = ' ';
            grid[rb][cb] = ' ';
        }

        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                char ch = grid[r][c];

                if (ch == '#') {
                    sb.append("██");
                } else {
                    sb.append("  ");
                }
                ;
                /*else if (ch == 'o') sb.append("  ");   // node
                else if (ch == '-') sb.append("==");   // horizontal edge
                else if (ch == '|') sb.append("||");   // vertical edge
                }
                 */
            }
            sb.append("\n");
        }

        return sb.toString();
    }


}