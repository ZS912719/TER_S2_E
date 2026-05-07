package com.pacman.engine;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.pacman.GUI.GameRenderer;
import com.pacman.engine.ai.ghost.AiRegistry;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.handlers.APIHandler;
import com.pacman.engine.handlers.CollisionHandler;
import com.pacman.engine.handlers.GameController;
import com.pacman.engine.handlers.PickupHandler;
import com.pacman.engine.model.MazeMap;
import com.pacman.engine.replay.JSONReplayRepository;
import com.pacman.engine.replay.ReplayRepository;
import com.pacman.generator.Maze;
import com.pacman.generator.MazeGenerator;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static java.lang.Math.random;

public class EngineLauncher {

    public static void main(String[] args) throws JsonProcessingException {

        long randomSeed=(long) (Math.random() * 1000000);
        int width=29;
        int height=31;


        APIHandler apiHandler= new APIHandler();

        MazeMap mazeMap = apiHandler.createNewMaze(width,height,randomSeed);


        AiRegistry aiRegistry= new AiRegistry();


        WorldFactory factory= new WorldFactory(mazeMap,aiRegistry);

        Pacman pacman = factory.createPacman();
        // Pacman pacman = factory.createAIPacman("Tactical");
        
        List<Ghost> ghosts = factory.createGhosts();

        Set<Integer> bigCoins = new HashSet<>(factory.createBigCoins(pacman.getNodeId()));
        Set<Integer> coins = new HashSet<>(factory.createCoins(pacman.getNodeId(), bigCoins));

        GameState gameState = new GameState(mazeMap, pacman, ghosts, coins, bigCoins);
        gameState.recordPacmanTrail(pacman.getNodeId());

        ReplayRepository replayRepository = new JSONReplayRepository();
        GameEngine gameEngine = new GameEngine(gameState, new CollisionHandler(), new PickupHandler(), replayRepository, factory,aiRegistry, apiHandler);
        GameController gameController = new GameController(gameEngine);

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
                new GameRenderer(mazeMap, gameState, gameEngine, gameController,replayRepository),
                config
        );
    }

}