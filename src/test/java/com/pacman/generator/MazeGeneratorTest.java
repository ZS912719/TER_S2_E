/*package com.pacman.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class MazeGeneratorTest {
    private final int MAZE_WIDTH = 14;
    private final int MAZE_HEIGHT = 15;
    private final long SEED = 33;
    
    private Maze maze;
    private MazeGenerator generator;

    @BeforeEach
    void setUp() {
        this.maze = new Maze(MAZE_WIDTH, MAZE_HEIGHT);
        this.generator = new MazeGenerator(maze, SEED);
    }

    @Test
    @DisplayName("Should generate a map with correct dimensions")
    void testMazeDimensionsAreCorrect() {
        assertEquals(MAZE_WIDTH, generator.getMaze().getWidth(), "Maze width should match the specified width.");
        assertEquals(MAZE_HEIGHT, generator.getMaze().getHeight(), "Maze height should match the specified height.");
        
        int expectedExpandedWidth = MAZE_WIDTH * 2 + 1;
        int expectedExpandedHeight = MAZE_HEIGHT * 2 + 1;
        
        assertEquals(expectedExpandedWidth, generator.getExpandedWidth(), "Expanded width is incorrect.");
        assertEquals(expectedExpandedHeight, generator.getExpandedHeight(), "Expanded height is incorrect.");
    }

    @Test
    @DisplayName("Same seed should generate exactly the same maze")
    void testDeterministicGenerationWithSameSeed() {
        long currentSeed = generator.getSeed();
        Map<Integer, List<Integer>> initialNavigationGraph = generator.getNavigationGraph();

        Maze newMaze = new Maze(MAZE_WIDTH, MAZE_HEIGHT);
        MazeGenerator newGenerator = new MazeGenerator(newMaze, currentSeed);
        Map<Integer, List<Integer>> newNavigationGraph = newGenerator.getNavigationGraph();
        
        assertEquals(initialNavigationGraph, newNavigationGraph, "Generators with the same seed must produce identical graphs.");
    }

    @Test
    @DisplayName("Different seeds should generate different mazes")
    void testDifferentSeedsProduceDifferentMazes() {
        long differentSeed = SEED + 1;
        Map<Integer, List<Integer>> initialNavigationGraph = generator.getNavigationGraph();

        Maze newMaze = new Maze(MAZE_WIDTH, MAZE_HEIGHT);
        MazeGenerator newGenerator = new MazeGenerator(newMaze, differentSeed);
        Map<Integer, List<Integer>> differentNavigationGraph = newGenerator.getNavigationGraph();

        assertNotEquals(initialNavigationGraph, differentNavigationGraph, "Generators with different seeds should produce different graphs.");
    }

    @Test
    @DisplayName("Verify that the generated maze is fully connected (excluding Ghost House)")
    void testGraphIsFullyConnectedOutsideGhostHouse() {
        Map<Integer, List<Integer>> navGraph = generator.getNavigationGraph();

        assertNotNull(navGraph, "Navigation graph should not be null");
        assertFalse(navGraph.isEmpty(), "Navigation graph should not be empty");

        int expandedWidth = generator.getExpandedWidth();
        int expandedHeight = generator.getExpandedHeight();
        int centerX = expandedWidth / 2;
        int centerY = expandedHeight / 2;

        Set<Integer> ghostHouseNodes = new HashSet<>();
        // As defined in buildFinalGrid, Ghost house inner area
        for (int r = centerY - 1; r <= centerY + 1; r++) {
            for (int c = centerX - 3; c <= centerX + 3; c++) {
                ghostHouseNodes.add(r * expandedWidth + c);
            }
        }

        // Get all nodes outside the ghost house
        List<Integer> navigableNodes = new ArrayList<>(navGraph.keySet());
        navigableNodes.removeAll(ghostHouseNodes);
        
        assertFalse(navigableNodes.isEmpty(), "There should be navigable nodes outside the ghost house.");
        
        Collections.sort(navigableNodes);
        int startNode = navigableNodes.get(0);

        Set<Integer> visitedNodes = new HashSet<>();
        Queue<Integer> bfsQueue = new LinkedList<>();

        bfsQueue.add(startNode);
        visitedNodes.add(startNode);

        while (!bfsQueue.isEmpty()) {
            int currentNode = bfsQueue.poll();
            List<Integer> neighbors = navGraph.get(currentNode);

            if (neighbors != null) {
                for (int neighbor : neighbors) {
                    if (!ghostHouseNodes.contains(neighbor) && !visitedNodes.contains(neighbor)) {
                        visitedNodes.add(neighbor);
                        bfsQueue.add(neighbor);
                    }
                }
            }
        }

        int expectedNavigableCount = navigableNodes.size();
        int actualReachableCount = visitedNodes.size();

        assertEquals(expectedNavigableCount, actualReachableCount,
                String.format("Connectivity check failed. Total navigable nodes: %d, Reachable nodes: %d",
                        expectedNavigableCount, actualReachableCount));
    }

    @Test
    @DisplayName("No dead ends exist in the maze structure")
    void testNoDeadEndsInMazeGraph() {
        List<Node> mazeNodes = maze.getNodes();

        assertNotNull(mazeNodes, "Maze nodes list should not be null.");
        assertFalse(mazeNodes.isEmpty(), "Maze should contain nodes.");

        List<Integer> deadEndNodeIds = new ArrayList<>();

        for (Node node : mazeNodes) {
            int nodeId = node.getId();

            // A dead end has exactly 1 degree and is not protected (e.g., ghost house area)
            if (maze.getDegreeOfNode(nodeId) == 1 && !node.isProtected()) {
                deadEndNodeIds.add(nodeId);
            }
        }

        assertTrue(deadEndNodeIds.isEmpty(),
                String.format("Found %d dead end(s) in the maze. Violating Node IDs: %s",
                        deadEndNodeIds.size(), deadEndNodeIds));
    }

    @Test
    @DisplayName("Verify horizontal symmetry of the final generated grid")
    void testHorizontalSymmetryOfFinalGrid() {
        boolean[][] finalGrid = generator.getFinalGrid();
        int rows = generator.getExpandedHeight();
        int cols = generator.getExpandedWidth();

        assertNotNull(finalGrid, "Final grid should not be null.");

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols / 2; c++) {
                int mirroredCol = cols - 1 - c;
                assertEquals(finalGrid[r][c], finalGrid[r][mirroredCol], 
                        String.format("Asymmetry detected at row %d between col %d and %d", r, c, mirroredCol));
            }
        }
    }
}*/
