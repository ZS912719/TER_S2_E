package com.pacman.engine.handlers;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;

public class CollisionHandler {
    public void checkCollisions(GameState state) {
        int pacmanNode = state.getPacman().getNodeId();

        for (Ghost ghost : state.getGhosts()) {
            if (ghost.getNodeId() == pacmanNode) {
                if (state.areGhostsEdible()) {
                    ghost.respawn();
                } else {
                    state.respawnPacman();
                }
                return;
            }
        }
    }
}
