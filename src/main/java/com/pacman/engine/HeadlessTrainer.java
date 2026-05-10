// // path/TER_S2_E/src/main/java/com/pacman/engine/HeadlessTrainer.java
// package com.pacman.engine;

// import com.pacman.engine.ai.core.AiRegistry;
// import com.pacman.engine.ai.core.GhostAIType;
// import com.pacman.engine.ai.ghosts.SimpleHunterAI;
// import com.pacman.engine.ai.pacman.TacticalAI;
// import com.pacman.engine.entities.Pacman;
// import com.pacman.engine.handlers.APIHandler;
// import com.pacman.engine.handlers.CollisionHandler;
// import com.pacman.engine.handlers.GameController;
// import com.pacman.engine.handlers.PickupHandler;
// import com.pacman.engine.model.GhostConfig;
// import com.pacman.engine.model.MazeMap;
// import com.pacman.engine.replay.JSONReplayRepository;

// import java.io.File;
// import java.io.FileWriter;
// import java.io.PrintWriter;
// import java.util.Arrays;
// import java.util.List;
// import java.util.Set;

// /**
//  * Headless reinforcement learning trainer for the pure logic layer.
//  * Strips away all LibGDX graphics and rendering overhead to achieve rapid Q-Learning convergence with maximum CPU throughput.
//  */
// public class HeadlessTrainer {

//     private static final int TOTAL_EPISODES = 80000;
//     private static final int MAX_STEPS_PER_EPISODE = 30000; // Prevent falling into an endless hide-and-seek infinite loop
//     private static final float FIXED_DELTA_TIME = 0.016f;  // Simulate standard 60fps frame interval

//     public static void main(String[] args) {
//         System.out.println("[HeadlessTrainer] Starting High-Speed Q-Learning Training...");
//         long startTime = System.currentTimeMillis();

//         File logFile = new File("training_metrics.csv");

//         try (PrintWriter csvWriter = new PrintWriter(new FileWriter(logFile))){

//             csvWriter.println("Episode,StepsAlive,CoinsEaten,RemainingCoins,Epsilon,TotalReward,Result");
//             // 1. Initialize core logic dependencies (completely independent of AssetManager or SpriteBatch)
//             AiRegistry aiRegistry = new AiRegistry();
//             APIHandler apiHandler = new APIHandler();
//             CollisionHandler collisionHandler = new CollisionHandler();
//             PickupHandler pickupHandler = new PickupHandler();

//             int standardWidth = 29;
//             int standardHeight = 31;
//             apiHandler.preloadMazePool(500, standardWidth, standardHeight);
//             MazeMap initialMap = apiHandler.createMazeLocaly(standardWidth, standardHeight, 42);

//             WorldFactory worldFactory = new WorldFactory(initialMap, aiRegistry);

//             Pacman dummyPacman = new Pacman(0, null);
//             GameState gameState = new GameState(initialMap, dummyPacman, List.of(), Set.of(), Set.of());

//             GameEngine engine = new GameEngine(
//                     gameState, collisionHandler, pickupHandler, 
//                     new JSONReplayRepository(), worldFactory, aiRegistry, apiHandler
//             );
//             GameController controller = new GameController(engine);

//             // Set up classic ghost configurations
//             List<GhostConfig> ghostConfigs = Arrays.asList(
//                     new GhostConfig("Blue", GhostAIType.SWARM),
//                     new GhostConfig("Pink", GhostAIType.SWARM),
//                     new GhostConfig("Green", GhostAIType.SWARM),
//                     new GhostConfig("White", GhostAIType.SWARM)
//             );

//             TacticalAI tacticalAI = new TacticalAI(true); //TODO: activate training mode here!!
            
//             // 2. Main training loop
//             for (int episode = 1; episode <= TOTAL_EPISODES; episode++) {
//                 engine.startNewCustomGame(ghostConfigs);
//                 Pacman pacman = engine.getState().getPacman();
//                 pacman.setPacmanAI(tacticalAI);
//                 tacticalAI.prepareForNewEpisode();

//                 double currentEpsilon = tacticalAI.getQPolicy().getEpsilon();

//                 double progress = (double) episode / TOTAL_EPISODES;
//                 double currentAlpha = 0.2 - progress * (0.2 - 0.01);
//                 tacticalAI.getQTable().setAlpha(currentAlpha);

//                 int step = 0;
//                 int initialCoins = engine.getState().getCoins().size();
//                 String result = "TIMEOUT";

//                 while (step < MAX_STEPS_PER_EPISODE) {
//                     controller.update(FIXED_DELTA_TIME);
//                     engine.update(FIXED_DELTA_TIME);
                    
//                     if (engine.getState().getCoins().isEmpty()) {
//                         result = "WIN";
//                         break;
//                     }
                    
//                     if (tacticalAI.isEpisodeOver()) {
//                         result = "DEATH";
//                         break; 
//                     }
//                     step++;
//                 }

//                 int currentCoins = engine.getState().getCoins().size();
//                 int coinsEaten = initialCoins - currentCoins;

//                 double totalReward = tacticalAI.getCumulativeReward();
//                 csvWriter.printf("%d,%d,%d,%d,%.4f,%.2f,%s%n", 
//                     episode, step, coinsEaten, currentCoins, currentEpsilon, totalReward, result);

//                 // Log output and progress monitoring
//                if (episode % 100 == 0) {       
//                     System.out.printf("[Monitor] Ep: %d | Reward: %.2f | Epsilon: %.3f | Coins: %d | Result: %s%n", 
//                             episode, totalReward, currentEpsilon, coinsEaten, result);
                    
//                     tacticalAI.saveQTableToDisk();
//                     csvWriter.flush(); 
//                 }
//             }

//             long endTime = System.currentTimeMillis();
//             System.out.printf("[HeadlessTrainer] Training completed in %.2f seconds.%n", (endTime - startTime) / 1000.0);
            
//             // Normal JVM exit will automatically trigger the Runtime Shutdown Hook in TacticalAI to persist the Q-Table to disk

//         } catch (Exception e) {
//             e.printStackTrace();
//         }
//     }
// }