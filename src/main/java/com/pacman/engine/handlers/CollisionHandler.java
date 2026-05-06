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
                    state.incrementGhostsEatenCount();
                } else {
                    state.loseLife();
                    if(!state.isLoss()){
                        state.respawnPacman();
                    }
                }
                return;
            }
        }
    }

    public boolean checkCollisionsComp(GameState state) {
        int pacmanNode = state.getPacman().getNodeId();

        for (Ghost ghost : state.getGhosts()) {
            if (ghost.getNodeId() == pacmanNode) {
                if (state.areGhostsEdible()) {
                    ghost.respawn();
                    state.incrementGhostsEatenCount();
                } else {
                    state.respawnPacman();
                    return true;
                }

            }
        }
        return false;
    }


}
