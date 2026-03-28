package com.pacman.engine;
import com.pacman.engine.ai.RandomMoveAI;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class WorldFactory {
        private final MazeMap map;

        public WorldFactory(MazeMap map) {
            this.map = map;
        }

        public Pacman createPacman() {
            int startNode = findPacmanSpawnBelowGhostHouse();
            return new Pacman(startNode, Direction.LEFT);
        }

        public List<Ghost> createGhosts() {
            List<Ghost> ghosts = new ArrayList<>();
            int centerRow = map.getHeight() / 2;
            int centerCol = map.getWidth() / 2;
            int exitNode = findGhostHouseExit();

            List<Integer> spawnNodes = findGhostSpawnNodes(centerRow, centerCol);

            String[] names = {"Blue", "Pink", "Green", "White"};
            Direction[] dirs = {Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.DOWN};

            for (int i = 0; i < 4; i++) {
                Ghost ghost = new Ghost(names[i], spawnNodes.get(i), dirs[i]);
                ghost.setAI(new RandomMoveAI()); // Hier könnte man Blinky eine andere KI geben
                ghost.setForcedExitPath(buildForcedExitPath(ghost.getNodeId(), exitNode));
                ghosts.add(ghost);
            }
            return ghosts;
        }

        public Set<Integer> createBigCoins(int pacmanStart) {
            Set<Integer> bigCoins = new HashSet<>();
            int[][] cornerTargets = {{1, 1}, {1, map.getWidth() - 2}, {map.getHeight() - 2, 1}, {map.getHeight() - 2, map.getWidth() - 2}};

            for (int[] target : cornerTargets) {
                Integer node = findNearestValidNode(target[0], target[1]);
                if (node != null && node != pacmanStart && !isInsideGhostHouse(node)) {
                    bigCoins.add(node);
                }
            }
            return bigCoins;
        }

        public Set<Integer> createCoins(int pacmanStart, Set<Integer> bigCoins) {
            Set<Integer> coins = new HashSet<>();
            for (int nodeId = 0; nodeId < map.getWidth() * map.getHeight(); nodeId++) {
                if (!map.isValidNode(nodeId) || nodeId == pacmanStart || bigCoins.contains(nodeId) || isInsideGhostHouse(nodeId)) continue;
                coins.add(nodeId);
            }
            return coins;
        }


        private int findPacmanSpawnBelowGhostHouse() {
            int centerRow = map.getHeight() / 2;
            int centerCol = map.getWidth() / 2;
            for (int row = centerRow + 2; row < map.getHeight(); row++) {
                for (int offset = 0; offset < map.getWidth(); offset++) {
                    int left = map.getNodeId(row, centerCol - offset);
                    if (map.isValidNode(left)) return left;
                    int right = map.getNodeId(row, centerCol + offset);
                    if (map.isValidNode(right)) return right;
                }
            }
            throw new IllegalStateException("Kein Pacman Spawn gefunden.");
        }

        private int findGhostHouseExit() {
            int centerRow = map.getHeight() / 2;
            int centerCol = map.getWidth() / 2;
            for (int row = centerRow - 3; row >= 0; row--) {
                int node = map.getNodeId(row, centerCol);
                if (map.isValidNode(node)) return node;
            }
            throw new IllegalStateException("Kein Ghost House Exit gefunden.");
        }

        private List<Integer> findGhostSpawnNodes(int centerRow, int centerCol) {
            List<Integer> nodes = new ArrayList<>();
            for (int r = centerRow - 1; r <= centerRow + 1; r++) {
                for (int c = centerCol - 2; c <= centerCol + 2; c++) {
                    int node = map.getNodeId(r, c);
                    if (map.isValidNode(node)) nodes.add(node);
                }
            }
            return nodes;
        }

        private List<Integer> buildForcedExitPath(int startNode, int exitNode) {
            List<Integer> path = new ArrayList<>();
            int curR = map.getRow(startNode), curC = map.getCol(startNode);
            int exR = map.getRow(exitNode), exC = map.getCol(exitNode);

            while (curC != exC) { curC += (curC < exC ? 1 : -1); path.add(map.getNodeId(curR, curC)); }
            while (curR != exR) { curR += (curR < exR ? 1 : -1); path.add(map.getNodeId(curR, curC)); }
            return path;
        }

        private boolean isInsideGhostHouse(int nodeId) {
            int r = map.getRow(nodeId), c = map.getCol(nodeId);
            return r >= map.getHeight()/2 - 1 && r <= map.getHeight()/2 + 1 && c >= map.getWidth()/2 - 3 && c <= map.getWidth()/2 + 3;
        }

        private Integer findNearestValidNode(int r, int c) {
            for (int rad = 0; rad < Math.max(map.getWidth(), map.getHeight()); rad++) {
                for (int row = r-rad; row <= r+rad; row++) {
                    for (int col = c-rad; col <= c+rad; col++) {
                        if (row >= 0 && row < map.getHeight() && col >= 0 && col < map.getWidth()) {
                            int id = map.getNodeId(row, col);
                            if (map.isValidNode(id)) return id;
                        }
                    }
                }
            }
            return null;
        }
    }
