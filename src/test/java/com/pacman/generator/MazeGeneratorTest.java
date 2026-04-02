package com.pacman.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class MazeGeneratorTest {
    private final Maze maze = new Maze(14,15);
    private MazeGenerator generator;

    @BeforeEach
    void setUp(){
        long seed = 33;
        this.generator = new MazeGenerator(maze, seed);
        JSONGenerator jsonGenerator = new JSONGenerator(generator);
        jsonGenerator.generateJSONFile();
    }

    @Test
    @DisplayName("Should generate a map with correct dimensions")
    void shouldGenerateCorrectDimensions() {
        assertEquals(14, generator.getMaze().getWidth());
        assertEquals(15, generator.getMaze().getHeight());
    }

    @Test
    @DisplayName("Same seed should generate same maze")
    void sameSeedShouldGenerateSameMaze() {
        long seed = generator.getSeed();
        java.util.Map<Integer, java.util.List<Integer>> navigationGraph =  generator.getNavigationGraph();

        MazeGenerator newMaze = new MazeGenerator(new Maze(14,15),seed);
        java.util.Map<Integer, java.util.List<Integer>> newNavigationGraph = newMaze.getNavigationGraph();
        assertEquals(navigationGraph, newNavigationGraph);
    }

    @Test
    @DisplayName("Verify that the generated maze is fully connected (excluding Ghost House)")
    void testMazeReachability() {
        Map<Integer, List<Integer>> graph = generator.getNavigationGraph();

        assertNotNull(graph, "Navigation graph should not be null");
        assertFalse(graph.isEmpty(), "Navigation graph should not be empty");

        int expandedWidth = generator.getExpandedWidth();
        int expandedHeight = generator.getExpandedHeight();
        int centerX = expandedWidth / 2;
        int centerY = expandedHeight / 2;

        Set<Integer> ghostHouseNodes = new HashSet<>();
        for (int r = centerY - 1; r <= centerY + 1; r++) {
            for (int c = centerX - 3; c <= centerX + 3; c++) {
                ghostHouseNodes.add(r * expandedWidth + c);
            }
        }

        //we start by the smallest index node
        List<Integer> sortedNodes = new ArrayList<>(graph.keySet());
        sortedNodes.removeAll(ghostHouseNodes);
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
                    if (!ghostHouseNodes.contains(neighbor) && !visited.contains(neighbor)) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }

        int totalNavigableNodes = 0;
        for (Integer node : graph.keySet()) {
            if (!ghostHouseNodes.contains(node)) {
                totalNavigableNodes++;
            }
        }
        
        int reachableNodes = visited.size();

        assertEquals(totalNavigableNodes, reachableNodes,
                String.format("Maze connectivity broken! Disconnected islands found. Total Nodes: %d, Reachable from top-left: %d",
                        totalNavigableNodes, reachableNodes));

    }

    @Test
    @DisplayName("No dead end")
    void testNoDeadEnd(){
        List<Node> nodes = maze.getNodes();

        assertNotNull(nodes);
        assertFalse(nodes.isEmpty());

        List<Integer> deadEndNodes = new ArrayList<>();

        for (Node node: nodes) {
            int nodeId = node.getId();

            // Definition of a dead end: A node with 1 neighbor
            if (maze.getDegreeOfNode(nodeId) == 1 && !maze.getNodes().get(nodeId).isProtected) {
                deadEndNodes.add(nodeId);
            }
        }

        // If the list is empty, the assertion passes. Otherwise, it prints exactly WHICH nodes failed.
        assertTrue(deadEndNodes.isEmpty(),
                String.format("Structural Failure: Found %d dead end(s) in the maze. Violating Node IDs: %s",
                        deadEndNodes.size(), deadEndNodes));
    }
}