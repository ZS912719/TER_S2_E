
package com.pacman.engine.ai.core;

import com.pacman.engine.model.Direction;
import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;

public interface GhostAI {
    Direction getNextDirection(Ghost ghost, GameState state);
}
