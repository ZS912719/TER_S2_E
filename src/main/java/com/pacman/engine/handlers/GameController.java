package com.pacman.engine.handlers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.pacman.GUI.ui.ReplayMenu;
import com.pacman.engine.ai.pacman.PacmanAI;
import com.pacman.engine.model.Direction;
import com.pacman.engine.GameEngine;
import com.pacman.engine.entities.Pacman;
import lombok.Getter;
import lombok.Setter;

public class GameController extends InputAdapter{
    private final GameEngine gameEngine;
    @Setter
    private ReplayMenu replayMenu;

    private Direction queuedDirection = null;
    private boolean gameStarted = false;
    @Getter
    private float moveCooldown = 0f;
    @Setter
    private PacmanAI pacmanAI = null;

    public GameController(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }


    public void update(float delta) {
        if (gameEngine.isReplaying() || (replayMenu != null && replayMenu.isVisible()) || gameEngine.isGameOver()) {
            return;
        }
        
        Pacman pacman = gameEngine.getState().getPacman();
        
        if (pacmanAI != null) {
            gameStarted = true;
        } else {
            updateInput();
        }
        
        if (!gameStarted) {
            return;
        }

        moveCooldown -= delta;

        if (moveCooldown <= 0f) {
            if (pacmanAI != null) {
                queuedDirection = pacmanAI.getNextDirection(pacman, gameEngine.getState());
            }
            
            pacman.setPreviousNodeId(pacman.getNodeId());
            boolean turned = gameEngine.movePacman(queuedDirection);
            if (!turned) {
                gameEngine.movePacman(pacman.getDirection());
            }
            moveCooldown += gameEngine.getPacmanMoveInterval();
        }
    }

    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.ESCAPE) {
            if (replayMenu != null) {
                replayMenu.toggle();
                return true;
            }
        }
        if (gameEngine.isReplaying()) {
            switch (keycode) {
                case Input.Keys.SPACE:
                    gameEngine.setReplayPaused(!gameEngine.isReplayPaused());
                    break;
                case Input.Keys.NUM_1: gameEngine.setReplaySpeed(1.0f); break;
                case Input.Keys.NUM_2: gameEngine.setReplaySpeed(2.0f); break;
                case Input.Keys.NUM_3: gameEngine.setReplaySpeed(0.5f); break;
            }
            return true;
        }
        return false;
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

    public void clearAI() {
        this.pacmanAI = null;
    }
}
