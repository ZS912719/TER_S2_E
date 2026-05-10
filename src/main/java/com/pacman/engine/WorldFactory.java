package com.pacman.engine;
import com.pacman.engine.ai.core.AiRegistry;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.ai.core.GhostAIType;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.ai.pacman.PacmanAIRegistry;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.GhostConfig;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class WorldFactory {


        private final MazeMap map;
        private final AiRegistry aiRegistry;
        private final PacmanAIRegistry pacmanAiRegistry;

        public WorldFactory(MazeMap map, AiRegistry aiReg) {
            this.map = map;
            this.aiRegistry=aiReg;
            this.pacmanAiRegistry = new PacmanAIRegistry();
        }

        public Pacman createPacman() {
            int startNode = findPacmanSpawnBelowGhostHouse();
            return new Pacman(startNode, Direction.LEFT);
        }

        public Pacman createAIPacman(String aiType){
            int startNode = findPacmanSpawnBelowGhostHouse();
            Pacman pacman = new Pacman(startNode, Direction.LEFT);
            pacman.setPacmanAI(pacmanAiRegistry.createAI(aiType));
            return pacman;
        }

        public List<Ghost> createGhosts() {
            List<GhostConfig> defaults = Arrays.asList(
                    new GhostConfig("Blue", GhostAIType.RANDOM),
                    new GhostConfig("Pink", GhostAIType.RANDOM),
                    new GhostConfig("Green", GhostAIType.RANDOM),
                    new GhostConfig("White", GhostAIType.RANDOM)
            );
            return createCustomGhosts(defaults);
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
            throw new IllegalStateException("No Pacman spawn found.");
        }

        private int findGhostHouseExit() {
            int centerRow = map.getHeight() / 2;
            int centerCol = map.getWidth() / 2;
            for (int row = centerRow - 3; row >= 0; row--) {
                int node = map.getNodeId(row, centerCol);
                if (map.isValidNode(node)) return node;
            }
            throw new IllegalStateException("No Ghost house exit found");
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

        public List<Ghost> createCustomGhosts(List<GhostConfig> configs){
            List<Ghost> ghosts = new ArrayList<>();
            int exitNode = findGhostHouseExit();
            List<Integer> spawnNodes = findGhostSpawnNodes(map.getHeight() / 2, map.getWidth() / 2);

            if (spawnNodes.isEmpty()) throw new IllegalStateException("No Ghost Spawnpoint found!");

            for (int i = 0; i < configs.size(); i++) {
                GhostConfig config = configs.get(i);
                int startNode = spawnNodes.get(i % spawnNodes.size());
                GhostAI ai = aiRegistry.createAI(config.getAiType());
                Ghost ghost = new Ghost(config.getColor(), startNode, Direction.UP, config);
                ghost.setAI(ai);
                ghost.setForcedExitPath(buildForcedExitPath(startNode, exitNode));
                ghosts.add(ghost);
            }
            return ghosts;
        }

        public int getWidth(){
            return map.getWidth();
        }

        public int getHeight(){
            return map.getHeight();
        }
    }
