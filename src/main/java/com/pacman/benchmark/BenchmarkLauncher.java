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
        int repetitions = 10;
        int[] mazeWidths = {29, 39, 49};
        int[] mazeHeights = {31, 41, 51};
        int[] teamSizes = {1, 2, 4};
        String[] ghostColors = {"Blue", "Pink", "Green", "White"};
        AiRegistry aiRegistry = new AiRegistry();
        List<String> availableGhostAIs = new ArrayList<>(aiRegistry.getAvailableAIs());
        PacmanAIRegistry pacmanAIRegistry = new PacmanAIRegistry();
        Set<String> availablePacmanAIs = pacmanAIRegistry.getAvailableAIs();

        try (PrintWriter writer = new PrintWriter(new FileWriter(FIND_POINT_CSV_PATH))) {
            writer.println("MazeWidth,MazeHeight,Seed,Repetition,TeamSize,GhostAIs,BenchmarkType,FirstGhostTicks,AllGhostsTicks");
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(CATCH_PACMAN_CSV_PATH))) {
            writer.println("MazeWidth,MazeHeight,Seed,Repetition,TeamSize,GhostAIs,PacmanAI,BenchmarkType,TicksToCatch,CoinsCollected,GhostsEaten,PacmanMapCoveragePercentage,GhostMapCoveragePercentage,AvgInterGhostDistance");
        }

        for (int width : mazeWidths) {
            for (int height : mazeHeights) {
                for (int teamSize : teamSizes) {
                    List<List<String>> teamCombinations = generateTeamCombinations(availableGhostAIs, teamSize);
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

    private static List<List<String>> generateTeamCombinations(List<String> availableAIs, int teamSize) {
        List<List<String>> combinations = new ArrayList<>();
        generateCombinationsRecursive(availableAIs, teamSize, new ArrayList<>(), combinations);
        return combinations;
    }

    private static void generateCombinationsRecursive(List<String> availableAIs, int teamSize, List<String> currentCombination, List<List<String>> combinations) {
        if (currentCombination.size() == teamSize) {
            combinations.add(new ArrayList<>(currentCombination));
            return;
        }

        for (String ai : availableAIs) {
            currentCombination.add(ai);
            generateCombinationsRecursive(availableAIs, teamSize, currentCombination, combinations);
            currentCombination.remove(currentCombination.size() - 1);
        }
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
        benchmarkFindPoint(gameEngine1, gameState1, seed, width, height, repetition, ghostConfigs, pacmanAI);

        // Setup for Part 2
        Pacman pacman2 = factory.createPacman();
        List<Ghost> ghosts2 = factory.createCustomGhosts(ghostConfigs);
        Set<Integer> bigCoins2 = new HashSet<>(factory.createBigCoins(pacman2.getNodeId()));
        Set<Integer> coins2 = new HashSet<>(factory.createCoins(pacman2.getNodeId(), bigCoins2));
        GameState gameState2 = new GameState(mazeMap, pacman2, ghosts2, coins2, bigCoins2);
        GameEngine gameEngine2 = new GameEngine(gameState2, new CollisionHandler(), new PickupHandler(), new JSONReplayRepository(), factory, aiRegistry, apiHandler);
        benchmarkCatchPacman(gameEngine2, gameState2, seed, width, height, repetition, ghostConfigs, pacmanAI);
    }

    private static void benchmarkFindPoint(GameEngine gameEngine, GameState gameState, long seed, int width, int height, int repetition, List<GhostConfig> ghostConfigs, PacmanAI pacmanAI) {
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

        while (!isPacmanCaught(gameState) && ticks < maxTicks) {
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
        int totalNavigableNodes = gameState.getMazeMap().getNavigationGraph().keySet().size();
        double pacmanMapCoveragePercentage = totalNavigableNodes > 0 ? (double) gameState.getVisitedNodesByPacman().size() / totalNavigableNodes * 100 : 0;
        double ghostMapCoveragePercentage = totalNavigableNodes > 0 ? (double) gameState.getVisitedNodesByGhosts().size() / totalNavigableNodes * 100 : 0;
        double avgInterGhostDistance = (distanceCalculationsCount > 0) ? totalDistanceSum / distanceCalculationsCount : -1;

        logCatchPacmanResult(width, height, seed, repetition, ghostConfigs, pacmanAI, ticksToCatch, coinsCollected, ghostsEaten, pacmanMapCoveragePercentage, ghostMapCoveragePercentage, avgInterGhostDistance);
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

    private static void logCatchPacmanResult(int width, int height, long seed, int repetition, List<GhostConfig> ghostConfigs, PacmanAI pacmanAI, int ticksToCatch, int coinsCollected, int ghostsEaten, double pacmanMapCoverage, double ghostMapCoverage, double avgGhostDist) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CATCH_PACMAN_CSV_PATH, true))) {
            String ghostAIs = ghostConfigs.stream().map(GhostConfig::getAiType).collect(Collectors.joining(";"));
            String pacmanAIType = pacmanAI.getClass().getSimpleName();
            writer.println(String.format(Locale.US, "%d,%d,%d,%d,%d,%s,%s,%s,%d,%d,%d,%.2f,%.2f,%.2f", width, height, seed, repetition, ghostConfigs.size(), ghostAIs, pacmanAIType, "CatchPacman", ticksToCatch, coinsCollected, ghostsEaten, pacmanMapCoverage, ghostMapCoverage, avgGhostDist));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
