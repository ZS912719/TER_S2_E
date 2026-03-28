package com.pacman.engine;

public interface GhostAI {
    Direction getNextDirection(Ghost ghost, GameState state);
}
