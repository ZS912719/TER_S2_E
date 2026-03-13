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
        int width = 29;
        int height = 31;
        MazeGenerator maze = new MazeGenerator(width, height);
    }

    @Test
    @DisplayName("Should generate a map with correct dimensions")
    void shouldGenerateCorrectDimensions() {
        assertEquals(29, maze.getWidth()); //TODO: need a getter
        assertEquals(31, maze.getHeight());
    }

    @Test
    @DisplayName("Same seed should generate same maze")
    void sameSeedShouldGenerateSameMaze() {
        long seed = maze.getSeed();
        java.util.Map<Integer, java.util.List<Integer>> navigationGraph =  maze.getNavigationGraph();

        MazeGenerator newMaze = new MazeGenerator(29, 31,seed);
        java.util.Map<Integer, java.util.List<Integer>> newNavigationGraph = newMaze.getNavigationGraph();
        assertSame(navigationGraph, newNavigationGraph);
    }

    @Test
    @DisplayName("Verify that the generated maze and Ghost House are fully connected")
    void testMazeReachability() {
        Map<Integer, List<Integer>> graph = maze.getNavigationGraph();

        assertNotNull(graph, "Navigation graph should not be null");
        assertFalse(graph.isEmpty(), "Navigation graph should not be empty");

        //we start by the smallest index node
        List<Integer> sortedNodes = new ArrayList<>(graph.keySet());
        Collections.sort(sortedNodes);
        int startNode = sortedNodes.get(0);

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
                    if (!visited.contains(neighbor)) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }

        int totalNavigableNodes = graph.size();
        int reachableNodes = visited.size();

        assertEquals(totalNavigableNodes, reachableNodes,
                String.format("Maze connectivity broken! Disconnected islands found. Total Nodes: %d, Reachable from top-left: %d",
                        totalNavigableNodes, reachableNodes));

    }
}
