package com.pacman.engine.handlers;

import com.pacman.engine.GameState;

public class PickupHandler {
    public void handle(int nodeId, GameState state) {
        if (state.hasBigCoin(nodeId)) {
            state.collectBigCoin(nodeId);
            state.incrementPowerPellets();
            return;
        }

        if (state.hasCoin(nodeId)) {
            state.collectCoin(nodeId);
        }
    }
}
