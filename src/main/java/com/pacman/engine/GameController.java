package com.pacman.engine;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class GameController {
    private final GameEngine gameEngine;

    private Direction heldDirection = null;
    private float moveCooldown = 0f;
    private static final float MOVE_INTERVAL = 0.12f;

    public GameController(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    public void update(float delta) {
        updateHeldDirection();

        moveCooldown -= delta;

        if (heldDirection != null && moveCooldown <= 0f) {
            boolean moved = gameEngine.movePacman(heldDirection);
            moveCooldown = moved ? MOVE_INTERVAL : MOVE_INTERVAL * 0.5f;
        }
    }

    private void updateHeldDirection() {
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            heldDirection = Direction.UP;
        } else if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            heldDirection = Direction.DOWN;
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            heldDirection = Direction.LEFT;
        } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            heldDirection = Direction.RIGHT;
        } else {
            heldDirection = null;
        }
    }
}