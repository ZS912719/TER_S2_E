package com.pacman.engine;

import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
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

public class EngineLauncher {

    public static void main(String[] args) {
        MazeGenerator generator = new MazeGenerator(new Maze(14,15),42);
        MazeMap mazeMap = MazeMap.fromGenerator(generator);
        AiRegistry aiRegistry= new AiRegistry();


        WorldFactory factory= new WorldFactory(mazeMap,aiRegistry);

        Pacman pacman = factory.createPacman();
        List<Ghost> ghosts = factory.createGhosts();

        Set<Integer> bigCoins = new HashSet<>(factory.createBigCoins(pacman.getNodeId()));
        Set<Integer> coins = new HashSet<>(factory.createCoins(pacman.getNodeId(), bigCoins));

        GameState gameState = new GameState(mazeMap, pacman, ghosts, coins, bigCoins);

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

        HeadlessApplicationConfiguration config = new HeadlessApplicationConfiguration();
        config.updatesPerSecond = 60;

        new HeadlessApplication(
                new com.badlogic.gdx.ApplicationAdapter() {
                    @Override
                    public void render() {
                        float delta = com.badlogic.gdx.Gdx.graphics.getDeltaTime();
                        gameController.update(delta);
                        gameEngine.update(delta);
                    }
                },
                config
        );
    }
}