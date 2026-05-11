package com.pacman.benchmark;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.pacman.engine.GameEngine;
import com.pacman.engine.GameState;
import com.pacman.engine.WorldFactory;
import com.pacman.engine.ai.core.AiRegistry;
import com.pacman.engine.ai.pacman.PacmanAI;
import com.pacman.engine.ai.pacman.PacmanAIRegistry;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.handlers.APIHandler;
import com.pacman.engine.handlers.CollisionHandler;
import com.pacman.engine.handlers.PickupHandler;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.GhostConfig;
import com.pacman.engine.model.MazeMap;
import com.pacman.engine.replay.JSONReplayRepository;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

public class BenchmarkLauncher {

    private static final String FIND_POINT_CSV_PATH = "benchmark_find_point_results.csv";
    private static final String CATCH_PACMAN_CSV_PATH = "benchmark_catch_pacman_results.csv";

    public static void main(String[] args) throws IOException {
        long seed = 123456L;
        // Reduced repetitions for a much faster benchmark
        int repetitions = 1;
        // Reduced to a small and large maze size to save time
        int[] mazeWidths = {29, 49};
        int[] mazeHeights = {31, 51};
        int[] teamSizes = {1, 2, 4};
        String[] ghostColors = {"Blue", "Pink", "Green", "White"};
        AiRegistry aiRegistry = new AiRegistry();
        List<String> availableGhostAIs = new ArrayList<>(aiRegistry.getAvailableAIs());
        PacmanAIRegistry pacmanAIRegistry = new PacmanAIRegistry();
        // Focus only on the advanced Pac-Man AIs
        Set<String> availablePacmanAIs = pacmanAIRegistry.getAvailableAIs().stream()
                .filter(ai -> !ai.equals("Human") && !ai.equals("Baseline") && !ai.equals("Random"))
                .collect(Collectors.toSet());

        try (PrintWriter writer = new PrintWriter(new FileWriter(FIND_POINT_CSV_PATH))) {
            writer.println("MazeWidth,MazeHeight,Seed,Repetition,TeamSize,GhostAIs,BenchmarkType,FirstGhostTicks,AllGhostsTicks");
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(CATCH_PACMAN_CSV_PATH))) {
            writer.println("MazeWidth,MazeHeight,Seed,Repetition,TeamSize,GhostAIs,PacmanAI,BenchmarkType,TicksToCatch,CoinsCollected,GhostsEaten,PowerPelletsEaten,ScorePerTick,PowerPelletEffectiveness,NearMisses,PacmanCorneredTime,AvgDistToClosestGhost,TimeToFirstPacmanSighting,TimeToFirstPowerPellet,PacmanMapCoveragePercentage,GhostMapCoveragePercentage,AvgInterGhostDistance");
        }

        for (int width : mazeWidths) {
            for (int height : mazeHeights) {
                for (int teamSize : teamSizes) {
                    List<List<String>> teamCombinations = getCuratedTeamCombinations(availableGhostAIs, teamSize);
                    for (List<String> teamCombination : teamCombinations) {
                        List<GhostConfig> ghostConfigs = new ArrayList<>();
                        for (int i = 0; i < teamSize; i++) {
                            ghostConfigs.add(new GhostConfig(ghostColors[i], teamCombination.get(i)));
                        }

                        for (String pacmanAiName : availablePacmanAIs) {
                            PacmanAI pacmanAI = pacmanAIRegistry.createAI(pacmanAiName);
                            System.out.println("Benchmarking: " + width + "x" + height + ", " + teamSize + " ghosts, AIs: " + teamCombination + ", Pacman AI: " + pacmanAiName);

                            for (int i = 0; i < repetitions; i++) {
                                long repetitionSeed = seed + i;
                                runBenchmark(width, height, repetitionSeed, i, ghostConfigs, pacmanAI);
                            }
                        }
                    }
                }
            }
        }
    }

    private static List<List<String>> getCuratedTeamCombinations(List<String> availableAIs, int teamSize) {
        List<List<String>> combinations = new ArrayList<>();

        // 1. Homogeneous Teams
        for (String ai : availableAIs) {
            combinations.add(Collections.nCopies(teamSize, ai));
        }

        // 2. Curated Heterogeneous Teams (only for size 4)
        if (teamSize == 4) {
            combinations.add(Arrays.asList("NEURAL_AMBUSHER", "NEURAL_AMBUSHER", "CARTOGRAPHER", "CARTOGRAPHER"));
            combinations.add(Arrays.asList("NEURAL_AMBUSHER", "NEURAL_AMBUSHER", "CARTOGRAPHER", "SIMPLE_HUNTER"));
            combinations.add(Arrays.asList("NEURAL_AMBUSHER", "SWARM", "SIMPLE_HUNTER", "CARTOGRAPHER"));
            combinations.add(Arrays.asList("SWARM","SWARM","SWARM","CARTOGRAPHER"));
        }
        
        // Remove duplicates
        return combinations.stream().distinct().collect(Collectors.toList());
    }

    private static void runBenchmark(int width, int height, long seed, int repetition, List<GhostConfig> ghostConfigs, PacmanAI pacmanAI) throws JsonProcessingException {
        APIHandler apiHandler = new APIHandler();
        MazeMap mazeMap = apiHandler.createNewMaze(width, height, seed);
        if (mazeMap == null) {
            System.err.println("Failed to generate maze for benchmark. Skipping.");
            return;
        }
        AiRegistry aiRegistry = new AiRegistry();
        WorldFactory factory = new WorldFactory(mazeMap, aiRegistry);

        // Setup for Part 1
        Pacman pacman1 = factory.createPacman();
        List<Ghost> ghosts1 = factory.createCustomGhosts(ghostConfigs);
        GameState gameState1 = new GameState(mazeMap, pacman1, ghosts1, new HashSet<>(), new HashSet<>());
        GameEngine gameEngine1 = new GameEngine(gameState1, new CollisionHandler(), new PickupHandler(), new JSONReplayRepository(), factory, aiRegistry, apiHandler);
        benchmarkFindPoint(gameEngine1, gameState1, seed, width, height, repetition, ghostConfigs);

        // Setup for Part 2
        Pacman pacman2 = factory.createPacman();
        List<Ghost> ghosts2 = factory.createCustomGhosts(ghostConfigs);
        Set<Integer> bigCoins2 = new HashSet<>(factory.createBigCoins(pacman2.getNodeId()));
        Set<Integer> coins2 = new HashSet<>(factory.createCoins(pacman2.getNodeId(), bigCoins2));
        GameState gameState2 = new GameState(mazeMap, pacman2, ghosts2, coins2, bigCoins2);
        GameEngine gameEngine2 = new GameEngine(gameState2, new CollisionHandler(), new PickupHandler(), new JSONReplayRepository(), factory, aiRegistry, apiHandler);
        benchmarkCatchPacman(gameEngine2, gameState2, seed, width, height, repetition, ghostConfigs, pacmanAI);
    }

    private static void benchmarkFindPoint(GameEngine gameEngine, GameState gameState, long seed, int width, int height, int repetition, List<GhostConfig> ghostConfigs) {
        List<Integer> validNodes = new ArrayList<>(gameState.getMazeMap().getNavigationGraph().keySet());
        if (validNodes.isEmpty()) return;

        Random random = new Random(seed);
        int targetNode = validNodes.get(random.nextInt(validNodes.size()));
        gameState.getPacman().setNodeId(targetNode);

        int ticks = 0;
        int maxTicks = 20 * width * height;
        Set<Ghost> ghostsAtTarget = new HashSet<>();
        int firstGhostTicks = -1;
        int allGhostsTicks = -1;

        while (ghostsAtTarget.size() < gameState.getGhosts().size() && ticks < maxTicks) {
            gameEngine.update(0.1f);
            for (Ghost ghost : gameState.getGhosts()) {
                if (ghost.getNodeId() == targetNode) {
                    if (firstGhostTicks == -1) {
                        firstGhostTicks = ticks;
                    }
                    ghostsAtTarget.add(ghost);
                }
            }
            ticks++;
        }
        if (ghostsAtTarget.size() == gameState.getGhosts().size()) {
            allGhostsTicks = ticks - 1;
        }

        logFindPointResult(width, height, seed, repetition, ghostConfigs, firstGhostTicks, allGhostsTicks);
    }

    private static void benchmarkCatchPacman(GameEngine gameEngine, GameState gameState, long seed, int width, int height, int repetition, List<GhostConfig> ghostConfigs, PacmanAI pacmanAI) {
        int ticks = 0;
        int maxTicks = 20 * width * height;

        double totalDistanceSum = 0;
        int distanceCalculationsCount = 0;
        List<Ghost> ghosts = gameState.getGhosts();
        int numGhosts = ghosts.size();

        // Declarations for new metrics
        int nearMissesCount = 0;
        int pacmanCorneredCount = 0;
        double totalClosestGhostDistance = 0;
        int closestGhostDistanceCalculationsCount = 0;
        int timeToFirstPacmanSighting = -1;
        int firstPowerPelletEatenTick = -1;

        while (!isPacmanCaught(gameState) && ticks < maxTicks) {
            // New Metrics Collection
            int pacmanNode = gameState.getPacman().getNodeId();
            List<Integer> pacmanValidMoves = gameEngine.getValidMoves(pacmanNode);

            // Near Misses
            if (isNearMiss(pacmanNode, ghosts, gameState.getMazeMap())) {
                nearMissesCount++;
            }

            // Pac-Man Cornered Time
            if (pacmanValidMoves.size() <= 1) { // 0 or 1 valid moves means cornered or dead-end
                pacmanCorneredCount++;
            }

            // Average Distance to Closest Ghost
            Optional<Ghost> closestGhost = ghosts.stream()
                .min(Comparator.comparingInt(g -> manhattanDistance(pacmanNode, g.getNodeId(), gameState.getMazeMap())));
            if (closestGhost.isPresent()) {
                totalClosestGhostDistance += manhattanDistance(pacmanNode, closestGhost.get().getNodeId(), gameState.getMazeMap());
                closestGhostDistanceCalculationsCount++;
            }

            // Time to First Pac-Man Sighting (by any ghost)
            if (timeToFirstPacmanSighting == -1) {
                for (Ghost ghost : ghosts) {
                    if (isPacmanVisibleToGhost(pacmanNode, ghost.getNodeId(), gameState.getMazeMap())) {
                        timeToFirstPacmanSighting = ticks;
                        break;
                    }
                }
            }

            // Time to First Power Pellet Eaten
            if (firstPowerPelletEatenTick == -1 && gameState.getPowerPelletsEatenCount() > 0) {
                firstPowerPelletEatenTick = ticks;
            }

            Direction nextDir = pacmanAI.getNextDirection(gameState.getPacman(), gameState);
            if (nextDir != null) {
                gameEngine.movePacman(nextDir);
            }
            gameEngine.update(0.1f);

            if (numGhosts > 1) {
                double currentTickDistance = 0;
                int pairs = 0;
                for (int i = 0; i < numGhosts; i++) {
                    for (int j = i + 1; j < numGhosts; j++) {
                        currentTickDistance += manhattanDistance(
                                ghosts.get(i).getNodeId(),
                                ghosts.get(j).getNodeId(),
                                gameState.getMazeMap()
                        );
                        pairs++;
                    }
                }
                if (pairs > 0) {
                    totalDistanceSum += (currentTickDistance / pairs);
                    distanceCalculationsCount++;
                }
            }

            ticks++;
        }

        int ticksToCatch = isPacmanCaught(gameState) ? ticks : -1;
        int coinsCollected = gameState.getCollectedCoinsCount();
        int ghostsEaten = gameState.getGhostsEatenCount();
        int powerPelletsEaten = gameState.getPowerPelletsEatenCount();
        int totalNavigableNodes = gameState.getMazeMap().getNavigationGraph().keySet().size();

        // New Metrics Calculations
        double scorePerTick = (ticks > 0) ? (double)(coinsCollected * 10 + ghostsEaten * 200) / ticks : 0;
        double powerPelletEffectiveness = (powerPelletsEaten > 0) ? (double)ghostsEaten / powerPelletsEaten : 0;
        int nearMisses = nearMissesCount;
        int pacmanCorneredTime = pacmanCorneredCount;
        double avgDistToClosestGhost = (closestGhostDistanceCalculationsCount > 0) ? totalClosestGhostDistance / closestGhostDistanceCalculationsCount : -1;
        // timeToFirstPacmanSighting is already set

        // Existing Metrics
        double pacmanMapCoveragePercentage = totalNavigableNodes > 0 ? (double) gameState.getVisitedNodesByPacman().size() / totalNavigableNodes * 100 : 0;
        double ghostMapCoveragePercentage = totalNavigableNodes > 0 ? (double) gameState.getVisitedNodesByGhosts().size() / totalNavigableNodes * 100 : 0;
        double avgInterGhostDistance = (distanceCalculationsCount > 0) ? totalDistanceSum / distanceCalculationsCount : -1;

        logCatchPacmanResult(width, height, seed, repetition, ghostConfigs, pacmanAI, ticksToCatch, coinsCollected, ghostsEaten, powerPelletsEaten, scorePerTick, powerPelletEffectiveness, nearMisses, pacmanCorneredTime, avgDistToClosestGhost, timeToFirstPacmanSighting, firstPowerPelletEatenTick, pacmanMapCoveragePercentage, ghostMapCoveragePercentage, avgInterGhostDistance);
    }

    private static boolean isNearMiss(int pacmanNode, List<Ghost> ghosts, MazeMap maze) {
        for (Ghost ghost : ghosts) {
            if (manhattanDistance(pacmanNode, ghost.getNodeId(), maze) == 1) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPacmanVisibleToGhost(int pacmanNode, int ghostNode, MazeMap maze) {
        // This is a simplified line-of-sight check.
        int pacmanRow = maze.getRow(pacmanNode);
        int pacmanCol = maze.getCol(pacmanNode);
        int ghostRow = maze.getRow(ghostNode);
        int ghostCol = maze.getCol(ghostNode);

        // Same row
        if (pacmanRow == ghostRow) {
            int startCol = Math.min(pacmanCol, ghostCol);
            int endCol = Math.max(pacmanCol, ghostCol);
            for (int col = startCol + 1; col < endCol; col++) {
                if (!maze.isNavigable(pacmanRow * maze.getWidth() + col)) {
                    return false; // Wall in between
                }
            }
            return true;
        }
        // Same column
        if (pacmanCol == ghostCol) {
            int startRow = Math.min(pacmanRow, ghostRow);
            int endRow = Math.max(pacmanRow, ghostRow);
            for (int row = startRow + 1; row < endRow; row++) {
                if (!maze.isNavigable(row * maze.getWidth() + pacmanCol)) {
                    return false; // Wall in between
                }
            }
            return true;
        }
        return false;
    }

    private static boolean isPacmanCaught(GameState gameState) {
        for (Ghost ghost : gameState.getGhosts()) {
            if (ghost.getNodeId() == gameState.getPacman().getNodeId()) {
                return true;
            }
        }
        return false;
    }

    private static int manhattanDistance(int a, int b, MazeMap map) {
        int ar = map.getRow(a);
        int ac = map.getCol(a);
        int br = map.getRow(b);
        int bc = map.getCol(b);
        return Math.abs(ar - br) + Math.abs(ac - bc);
    }

    private static void logFindPointResult(int width, int height, long seed, int repetition, List<GhostConfig> ghostConfigs, int firstGhostTicks, int allGhostsTicks) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FIND_POINT_CSV_PATH, true))) {
            String ghostAIs = ghostConfigs.stream().map(GhostConfig::getAiType).collect(Collectors.joining(";"));
            writer.println(String.format("%d,%d,%d,%d,%d,%s,%s,%d,%d", width, height, seed, repetition, ghostConfigs.size(), ghostAIs, "FindPoint", firstGhostTicks, allGhostsTicks));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void logCatchPacmanResult(int width, int height, long seed, int repetition, List<GhostConfig> ghostConfigs, PacmanAI pacmanAI, int ticksToCatch, int coinsCollected, int ghostsEaten, int powerPelletsEaten, double scorePerTick, double powerPelletEffectiveness, int nearMisses, int pacmanCorneredTime, double avgDistToClosestGhost, int timeToFirstPacmanSighting, int timeToFirstPowerPellet, double pacmanMapCoverage, double ghostMapCoverage, double avgGhostDist) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CATCH_PACMAN_CSV_PATH, true))) {
            String ghostAIs = ghostConfigs.stream().map(GhostConfig::getAiType).collect(Collectors.joining(";"));
            String pacmanAIType = pacmanAI.getClass().getSimpleName();
            writer.println(String.format(Locale.US, "%d,%d,%d,%d,%d,%s,%s,%s,%d,%d,%d,%d,%.2f,%.2f,%d,%d,%.2f,%d,%d,%.2f,%.2f,%.2f", width, height, seed, repetition, ghostConfigs.size(), ghostAIs, pacmanAIType, "CatchPacman", ticksToCatch, coinsCollected, ghostsEaten, powerPelletsEaten, scorePerTick, powerPelletEffectiveness, nearMisses, pacmanCorneredTime, avgDistToClosestGhost, timeToFirstPacmanSighting, timeToFirstPowerPellet, pacmanMapCoverage, ghostMapCoverage, avgGhostDist));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
