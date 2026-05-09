package com.pacman.engine.ai.pacman;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;

public interface PacmanAI {
    Direction getNextDirection(Pacman pacman, GameState state);
    default void onRespawn() {}
}
