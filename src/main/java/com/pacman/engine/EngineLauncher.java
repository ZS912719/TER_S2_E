package com.pacman.engine;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.pacman.GUI.GameRenderer;
import com.pacman.generator.MazeGenerator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EngineLauncher {

    public static void main(String[] args) {
        MazeGenerator generator = new MazeGenerator(14, 15);
        MazeMap mazeMap = MazeMap.fromGenerator(generator);

        int pacmanStart = findPacmanSpawnBelowGhostHouse(mazeMap);
        Pacman pacman = new Pacman(pacmanStart, Direction.LEFT);

        Set<Integer> bigCoins = createBigCoins(mazeMap, pacmanStart);
        Set<Integer> coins = createCoins(mazeMap, pacmanStart, bigCoins);

        List<Ghost> ghosts = createGhosts(mazeMap);

        GameState gameState = new GameState(mazeMap, pacman, ghosts, coins, bigCoins);
        GameEngine gameEngine = new GameEngine(gameState);
        GameController gameController = new GameController(gameEngine);

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Pac-Man Engine Test");
        config.setWindowedMode(1000, 900);
        config.useVsync(true);
        config.setForegroundFPS(60);

        new Lwjgl3Application(
                new GameRenderer(mazeMap, gameState, gameEngine, gameController),
                config
        );
    }

    private static int findPacmanSpawnBelowGhostHouse(MazeMap map) {
        int centerRow = map.getHeight() / 2;
        int centerCol = map.getWidth() / 2;

        for (int row = centerRow + 2; row < map.getHeight(); row++) {
            for (int offset = 0; offset < map.getWidth(); offset++) {
                int leftCol = centerCol - offset;
                int rightCol = centerCol + offset;

                if (leftCol >= 0) {
                    int leftNode = map.getNodeId(row, leftCol);
                    if (map.isValidNode(leftNode)) {
                        return leftNode;
                    }
                }

                if (rightCol < map.getWidth()) {
                    int rightNode = map.getNodeId(row, rightCol);
                    if (map.isValidNode(rightNode)) {
                        return rightNode;
                    }
                }
            }
        }

        throw new IllegalStateException("Impossible de trouver un spawn Pacman sous la ghost house.");
    }

    private static int findGhostHouseExit(MazeMap map) {
        int centerRow = map.getHeight() / 2;
        int centerCol = map.getWidth() / 2;

        for (int row = centerRow - 3; row >= 0; row--) {
            int node = map.getNodeId(row, centerCol);
            if (map.isValidNode(node)) {
                return node;
            }
        }

        throw new IllegalStateException("Impossible de trouver une sortie pour la ghost house.");
    }

    private static List<Integer> buildForcedExitPath(MazeMap map, int startNode, int exitNode) {
        List<Integer> path = new ArrayList<>();

        int currentRow = map.getRow(startNode);
        int currentCol = map.getCol(startNode);

        int exitRow = map.getRow(exitNode);
        int exitCol = map.getCol(exitNode);

        // 1) Se réaligner horizontalement vers la colonne de sortie
        while (currentCol < exitCol) {
            currentCol++;
            path.add(map.getNodeId(currentRow, currentCol));
        }
        while (currentCol > exitCol) {
            currentCol--;
            path.add(map.getNodeId(currentRow, currentCol));
        }

        // 2) Remonter jusqu’à la sortie
        while (currentRow > exitRow) {
            currentRow--;
            path.add(map.getNodeId(currentRow, currentCol));
        }

        // au cas où
        while (currentRow < exitRow) {
            currentRow++;
            path.add(map.getNodeId(currentRow, currentCol));
        }

        return path;
    }

    private static Set<Integer> createCoins(MazeMap map, int pacmanStart, Set<Integer> bigCoins) {
        Set<Integer> coins = new HashSet<>();

        for (int nodeId = 0; nodeId < map.getWidth() * map.getHeight(); nodeId++) {
            if (!map.isValidNode(nodeId)) continue;
            if (nodeId == pacmanStart) continue;
            if (bigCoins.contains(nodeId)) continue;
            if (isInsideGhostHouse(nodeId, map)) continue;

            coins.add(nodeId);
        }

        return coins;
    }

    private static Set<Integer> createBigCoins(MazeMap map, int pacmanStart) {
        Set<Integer> bigCoins = new HashSet<>();

        int[][] cornerTargets = {
                {1, 1},
                {1, map.getWidth() - 2},
                {map.getHeight() - 2, 1},
                {map.getHeight() - 2, map.getWidth() - 2}
        };

        for (int[] target : cornerTargets) {
            Integer node = findNearestValidNode(map, target[0], target[1]);
            if (node != null && node != pacmanStart && !isInsideGhostHouse(node, map)) {
                bigCoins.add(node);
            }
        }

        return bigCoins;
    }

    private static Integer findNearestValidNode(MazeMap map, int targetRow, int targetCol) {
        int maxRadius = Math.max(map.getWidth(), map.getHeight());

        for (int radius = 0; radius <= maxRadius; radius++) {
            for (int row = Math.max(0, targetRow - radius); row <= Math.min(map.getHeight() - 1, targetRow + radius); row++) {
                for (int col = Math.max(0, targetCol - radius); col <= Math.min(map.getWidth() - 1, targetCol + radius); col++) {
                    int nodeId = map.getNodeId(row, col);
                    if (map.isValidNode(nodeId)) {
                        return nodeId;
                    }
                }
            }
        }

        return null;
    }

    private static boolean isInsideGhostHouse(int nodeId, MazeMap map) {
        int row = map.getRow(nodeId);
        int col = map.getCol(nodeId);

        int centerRow = map.getHeight() / 2;
        int centerCol = map.getWidth() / 2;

        return row >= centerRow - 1 && row <= centerRow + 1
                && col >= centerCol - 3 && col <= centerCol + 3;
    }

    private static List<Ghost> createGhosts(MazeMap map) {
        List<Ghost> ghosts = new ArrayList<>();

        int centerRow = map.getHeight() / 2;
        int centerCol = map.getWidth() / 2;
        int exitNode = findGhostHouseExit(map);

        List<Integer> spawnNodes = new ArrayList<>();

        for (int row = centerRow - 1; row <= centerRow + 1; row++) {
            for (int col = centerCol - 2; col <= centerCol + 2; col++) {
                if (row < 0 || row >= map.getHeight() || col < 0 || col >= map.getWidth()) continue;

                int node = map.getNodeId(row, col);
                if (map.isValidNode(node)) {
                    spawnNodes.add(node);
                }
            }
        }

        if (spawnNodes.size() < 4) {
            throw new IllegalStateException("Not enough valid nodes near ghost house to place ghosts.");
        }

        Ghost Blue_ghost = new Ghost("Blue", spawnNodes.get(0), Direction.LEFT);
        Ghost Pink_ghost = new Ghost("Pink", spawnNodes.get(1), Direction.RIGHT);
        Ghost Green_ghost = new Ghost("Green", spawnNodes.get(2), Direction.UP);
        Ghost White_ghost = new Ghost("White", spawnNodes.get(3), Direction.DOWN);

        Blue_ghost.setForcedExitPath(buildForcedExitPath(map, Blue_ghost.getNodeId(), exitNode));
        Pink_ghost.setForcedExitPath(buildForcedExitPath(map, Pink_ghost.getNodeId(), exitNode));
        Green_ghost.setForcedExitPath(buildForcedExitPath(map, Green_ghost.getNodeId(), exitNode));
        White_ghost.setForcedExitPath(buildForcedExitPath(map, White_ghost.getNodeId(), exitNode));

        ghosts.add(Blue_ghost);
        ghosts.add(Pink_ghost);
        ghosts.add(Green_ghost);
        ghosts.add(White_ghost);

        return ghosts;
    }
}