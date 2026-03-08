package com.pacman.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class MazeGeneratorTest {
    private MazeGenerator maze;
    private UnionFind unionFind;

    @BeforeEach
    void setUp(){
        int width = 7;
        int height = 8;
        MazeGenerator maze = new MazeGenerator(width, height);
    }

//    @Test
//    @DisplayName("Should generate a map with correct dimensions")
//    void shouldGenerateCorrectDimensions() {
//        assertEquals(14, maze.getWidth());
//        assertEquals(15, maze.getHeight());
//    }

    @Test
    @DisplayName("Verify that the generated maze is fully connected (Graph Connectivity)")
    void testMazeReachability() {
        Map<Integer, List<Integer>> graph = java.util.Collections.unmodifiableMap(maze.getNavigationGraph()); //TODO: need a getter

        assertNotSame(null,graph);
        assertNotEquals(true,graph.isEmpty());

        // Pick an random starting node
        int startNode = graph.keySet().iterator().next();

        Set<Integer> visited = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();

        // Initialize BFS
        queue.add(startNode);
        visited.add(startNode);

        // Execute BFS
        while (!queue.isEmpty()) {
            int current = queue.poll();
            List<Integer> neighbors = graph.get(current);

            if (neighbors != null) {
                for (int neighbor : neighbors) {
                    // If neighbor hasn't been visited, mark it and enqueue it
                    if (!visited.contains(neighbor)) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }

        int totalNavigableNodes = graph.size();
        int reachableNodes = visited.size();

        assertEquals(totalNavigableNodes,reachableNodes);
    }
}
