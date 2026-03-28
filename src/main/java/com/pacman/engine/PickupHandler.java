package com.pacman.engine;

public class PickupHandler {
    public void handle(int nodeId, GameState state) {
        if (state.hasBigCoin(nodeId)) {
            state.collectBigCoin(nodeId);
            return;
        }

        if (state.hasCoin(nodeId)) {
            state.collectCoin(nodeId);
        }
    }
}
