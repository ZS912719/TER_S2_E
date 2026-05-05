package com.pacman.engine.ai.pacman.beliefs;

import java.util.concurrent.ConcurrentHashMap;
import com.pacman.engine.GameState;
import java.util.Map;


public  class BeliefBase {
    GameState gameState;
    Map<String, Object> beliefs =new ConcurrentHashMap<>();

    public BeliefBase(GameState gameState) {
        this.gameState = gameState;
    }

    public void addBelief(String key, Object value) {
        beliefs.put(key, value);
    }

    public Object getBelief(String key) {
        return this.beliefs.get(key);
    }

}