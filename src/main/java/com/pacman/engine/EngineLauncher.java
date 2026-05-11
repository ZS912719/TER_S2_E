package com.pacman.engine;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.pacman.GUI.GameRenderer;
import com.pacman.engine.ai.core.AiRegistry;
import com.pacman.engine.ai.pacman.PacmanAIRegistry;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.handlers.APIHandler;
import com.pacman.engine.handlers.CollisionHandler;
import com.pacman.engine.handlers.GameController;
import com.pacman.engine.handlers.PickupHandler;
import com.pacman.engine.model.GhostConfig;
import com.pacman.engine.model.MazeMap;
import com.pacman.engine.replay.JSONReplayRepository;
import com.pacman.engine.replay.ReplayRepository;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EngineLauncher {

    public static void main(String[] args) throws JsonProcessingException {

        long randomSeed=(long) (Math.random() * 1000000);
        int width=29;
        int height=31;


        APIHandler apiHandler= new APIHandler();

        MazeMap mazeMap = apiHandler.createNewMaze(width,height,randomSeed);


        AiRegistry aiRegistry= new AiRegistry();
        PacmanAIRegistry pacmanAIRegistry = new PacmanAIRegistry();

        WorldFactory factory= new WorldFactory(mazeMap,aiRegistry);

        Pacman pacman = factory.createPacman();

        List<GhostConfig> defaultGhostConfigs = Arrays.asList(
                new GhostConfig("Blue", "RANDOM"),
                new GhostConfig("Pink", "RANDOM"),
                new GhostConfig("Green", "RANDOM"),
                new GhostConfig("White", "RANDOM")
        );
        List<Ghost> ghosts = factory.createCustomGhosts(defaultGhostConfigs);

        Set<Integer> bigCoins = new HashSet<>(factory.createBigCoins(pacman.getNodeId()));
        Set<Integer> coins = new HashSet<>(factory.createCoins(pacman.getNodeId(), bigCoins));

        GameState gameState = new GameState(mazeMap, pacman, ghosts, coins, bigCoins);
        gameState.recordPacmanTrail(pacman.getNodeId());

        ReplayRepository replayRepository = new JSONReplayRepository();
        GameEngine gameEngine = new GameEngine(gameState, new CollisionHandler(), new PickupHandler(), replayRepository, factory,aiRegistry, apiHandler);
        gameEngine.setLastGhostConfig(defaultGhostConfigs);
        gameEngine.setLastWidth(width);
        gameEngine.setLastHeight(height);
        GameController gameController = new GameController(gameEngine);
        gameController.clearAI();

        String mazeId = "maze_" + System.currentTimeMillis();
        try {
            ((JSONReplayRepository) replayRepository).saveMaze(mazeId, mazeMap);
        } catch (IOException e) {
            e.printStackTrace();
        }
        gameEngine.initializeRecording(randomSeed,width,height);

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Pac-Man Group E");
        config.setWindowedMode(1000, 900);
        config.setForegroundFPS(60);

        new Lwjgl3Application(
                new GameRenderer(mazeMap, gameState, gameEngine, gameController,replayRepository,aiRegistry,pacmanAIRegistry),
                config
        );
    }

}
