package com.pacman.engine;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import lombok.Getter;

public class GameController {
    private final GameEngine gameEngine;

    private Direction queuedDirection = null;
    private boolean gameStarted = false;
    @Getter
    private float moveCooldown = 0f;
    private static final float MOVE_INTERVAL = 0.12f;

    public GameController(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    public void update(float delta) {
        updateInput();
        if (!gameStarted) {
            return;
        }
        moveCooldown -= delta;

        if (moveCooldown <= 0f) {
            Pacman pacman = gameEngine.getState().getPacman();
            boolean turned = gameEngine.movePacman(queuedDirection);
            if (!turned) {
                gameEngine.movePacman(pacman.getDirection());
            }
            moveCooldown = MOVE_INTERVAL;
        }
    }

    private void updateInput() {
        Direction inputDir=null;
        if (Gdx.input.isKeyPressed(Input.Keys.UP))    inputDir = Direction.UP;
        else if (Gdx.input.isKeyPressed(Input.Keys.DOWN))  inputDir = Direction.DOWN;
        else if (Gdx.input.isKeyPressed(Input.Keys.LEFT))  inputDir = Direction.LEFT;
        else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) inputDir = Direction.RIGHT;

        if (inputDir != null) {
            queuedDirection = inputDir;
            gameStarted = true;
        }
    }
}