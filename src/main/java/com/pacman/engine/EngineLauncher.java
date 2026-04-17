package com.pacman.engine;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.pacman.GUI.GameRenderer;
import com.pacman.engine.ai.AiRegistry;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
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

        String baseuri="https://maze-generator-g24a.onrender.com/api/";
        int randomSeed=(int) (Math.random() * 1000000);
        int width=14;
        int height=15;
        String json="";

        HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseuri+"generateMaze?seed="+randomSeed+"&width="+width+"&height="+height))
                    .GET()
                    .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                json = response.body();
            } else {
                System.err.println("Error: " + response.statusCode());
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }


        MazeMap mazeMap = new MazeMap(json);


        AiRegistry aiRegistry= new AiRegistry();


        WorldFactory factory= new WorldFactory(mazeMap,aiRegistry);

        Pacman pacman = factory.createPacman();
        List<Ghost> ghosts = factory.createGhosts();

        Set<Integer> bigCoins = new HashSet<>(factory.createBigCoins(pacman.getNodeId()));
        Set<Integer> coins = new HashSet<>(factory.createCoins(pacman.getNodeId(), bigCoins));

        GameState gameState = new GameState(mazeMap, pacman, ghosts, coins, bigCoins);
        gameState.recordPacmanTrail(pacman.getNodeId());

        ReplayRepository replayRepository = new JSONReplayRepository();
        GameEngine gameEngine = new GameEngine(gameState, new CollisionHandler(), new PickupHandler(), replayRepository, factory,aiRegistry);
        GameController gameController = new GameController(gameEngine);

        String mazeId = "maze_" + System.currentTimeMillis();
        try {
            ((JSONReplayRepository) replayRepository).saveMaze(mazeId, mazeMap);
        } catch (IOException e) {
            e.printStackTrace();
        }
        gameEngine.initializeRecording(mazeId);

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