package com.pacman.engine;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.pacman.GUI.GameRenderer;
import com.pacman.generator.MazeGenerator;

import java.util.List;
import java.util.Set;

public class EngineLauncher {

    public static void main(String[] args) {
        MazeGenerator generator = new MazeGenerator(14, 15);
        MazeMap mazeMap = MazeMap.fromGenerator(generator);

        WorldFactory factory= new WorldFactory(mazeMap);

        Pacman pacman = factory.createPacman();
        List<Ghost> ghosts = factory.createGhosts();
        Set<Integer> bigCoins = factory.createBigCoins(pacman.getNodeId());
        Set<Integer> coins = factory.createCoins(pacman.getNodeId(), bigCoins);

        GameState gameState = new GameState(mazeMap, pacman, ghosts, coins, bigCoins);
        GameEngine gameEngine = new GameEngine(gameState, new CollisionHandler(), new PickupHandler());
        GameController gameController = new GameController(gameEngine);

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Pac-Man Group E");
        config.setWindowedMode(1000, 900);
        config.setForegroundFPS(60);

        new Lwjgl3Application(
                new GameRenderer(mazeMap, gameState, gameEngine, gameController),
                config
        );
    }

}