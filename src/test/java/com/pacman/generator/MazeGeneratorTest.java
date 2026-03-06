package com.pacman.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedList;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MazeGeneratorTest {
    private MazeGenerator maze;
    private UnionFind unionFind;
    private int width;
    private int height;

    @BeforeEach
    void setUp(){
        this.width = 7;
        this.height = 8;
        MazeGenerator maze = new MazeGenerator(width, height);
    }

//    @Test
//    @DisplayName("Should generate a map with correct dimensions")
//    void shouldGenerateCorrectDimensions() {
//        assertEquals(14, maze.getWidth());
//        assertEquals(15, maze.getHeight());
//    }


    //TODO: adapt to the new code
//    @Test
//    @DisplayName("Verify that the generated maze is fully connected (Graph Connectivity)")
//    void testMazeReachability() {
//        int totalCells = maze.getHeight() * maze.getWidth();
//        int[] grid = maze.getGrid();
//
//        boolean[] visited = new boolean[totalCells];
//        int visitedCount = 0;
//
//        Queue<Integer> queue = new LinkedList<>();
//
//        // Start BFS from top-left corner (0,0) -> index 0
//        queue.add(0);
//        visited[0] = true;
//        visitedCount++;
//
//        while (!queue.isEmpty()) {
//            int currentIdx = queue.poll();
//            int currentVal = grid[currentIdx];
//
//            int r = currentIdx / width;
//            int c = currentIdx % width;
//
//            // Check North
//            if ((currentVal & WALL_N) == 0) { // No wall North
//                int neighborIdx = (r - 1) * width + c;
//                if (r > 0 && !visited[neighborIdx]) {
//                    visited[neighborIdx] = true;
//                    visitedCount++;
//                    queue.add(neighborIdx);
//                }
//            }
//
//            // Check South
//            if ((currentVal & WALL_S) == 0) { // No wall South
//                int neighborIdx = (r + 1) * width + c;
//                if (r < height - 1 && !visited[neighborIdx]) {
//                    visited[neighborIdx] = true;
//                    visitedCount++;
//                    queue.add(neighborIdx);
//                }
//            }
//
//            // Check West
//            if ((currentVal & WALL_W) == 0) { // No wall West
//                int neighborIdx = r * width + (c - 1);
//                if (c > 0 && !visited[neighborIdx]) {
//                    visited[neighborIdx] = true;
//                    visitedCount++;
//                    queue.add(neighborIdx);
//                }
//            }
//
//            // Check East
//            if ((currentVal & WALL_E) == 0) { // No wall East
//                int neighborIdx = r * width + (c + 1);
//                if (c < width - 1 && !visited[neighborIdx]) {
//                    visited[neighborIdx] = true;
//                    visitedCount++;
//                    queue.add(neighborIdx);
//                }
//            }
//        }
//
//        assertEquals(totalCells, visitedCount,
//                "The maze contains unreachable areas (islands). Visited count should match total cells.");
//    }


}
