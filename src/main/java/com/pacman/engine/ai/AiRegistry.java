package com.pacman.engine.ai;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AiRegistry {
    private final Map<String, GhostAI> registry = new HashMap<>();

    public AiRegistry() {
        registry.put("Random", new RandomMoveAI());
        registry.put("SimpleHunter", new SimpleHunterAI());
    }

    public GhostAI getAI(String name) {
        return registry.getOrDefault(name, registry.get("Random"));
    }

    public Set<String> getAvailableAIs() {
        return registry.keySet();
    }
}
