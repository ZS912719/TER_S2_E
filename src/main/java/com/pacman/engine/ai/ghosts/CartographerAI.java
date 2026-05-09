package com.pacman.engine.ai.ghosts;

import com.pacman.engine.ai.cartographer.CartographerPolicy;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.model.Direction;
import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;

public class CartographerAI implements GhostAI {

    private final CartographerPolicy policy = new CartographerPolicy();

    @Override
    public Direction getNextDirection(Ghost ghost, GameState state) {
        return policy.chooseDirection(ghost, state);
    }
}