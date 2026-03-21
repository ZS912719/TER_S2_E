/*package com.pacman.generator;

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
        this.maze = new MazeGenerator(width, height);
    }

    @Test
    @DisplayName("Should generate a map with correct dimensions")
    void shouldGenerateCorrectDimensions() {
        assertEquals(29, maze.getWidth());
        assertEquals(31, maze.getHeight());
    }

    @Test
    @DisplayName("Same seed should generate same maze")
    void sameSeedShouldGenerateSameMaze() {
        long seed = maze.getSeed();
        java.util.Map<Integer, java.util.List<Integer>> navigationGraph =  maze.getNavigationGraph();

        MazeGenerator newMaze = new MazeGenerator(29, 31,seed);
        java.util.Map<Integer, java.util.List<Integer>> newNavigationGraph = newMaze.getNavigationGraph();
        assertEquals(navigationGraph, newNavigationGraph);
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

    @Test
    @DisplayName("No dead end")
    void testNoDeadEnd(){
        Map<Integer, List<Integer>> graph = maze.getNavigationGraph();

        // 1. Fail-Safe Preconditions
        assertNotNull(graph, "Navigation graph should not be null");
        assertFalse(graph.isEmpty(), "Navigation graph should not be empty");

        // 2. Collection to aggregate all violations for a comprehensive failure report
        List<Integer> deadEndNodes = new ArrayList<>();

        // 3. Scan the entire graph
        for (Map.Entry<Integer, List<Integer>> entry : graph.entrySet()) {
            int nodeId = entry.getKey();
            List<Integer> neighbors = entry.getValue();

            // Definition of a dead end: A node with 1 neighbor (cul-de-sac) or 0 neighbors (isolated)
            if (neighbors == null || neighbors.size() < 2) {
                deadEndNodes.add(nodeId);
            }
        }

        // 4. Assertion with detailed telemetry
        // If the list is empty, the assertion passes. Otherwise, it prints exactly WHICH nodes failed.
        assertTrue(deadEndNodes.isEmpty(),
                String.format("Structural Failure: Found %d dead end(s) in the maze. Violating Node IDs: %s",
                        deadEndNodes.size(), deadEndNodes.toString()));
    }
}
*/