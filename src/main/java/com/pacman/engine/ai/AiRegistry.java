package com.pacman.engine.ai;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class AiRegistry {

    private final Map<String, Supplier<GhostAI>> registry = new HashMap<>();

    public AiRegistry() {
        registry.put("Random", RandomMoveAI::new);
        registry.put("SimpleHunter", SimpleHunterAI::new);
        registry.put("Social", SocialGhostAI::new);
    }

    public GhostAI createAI(String name) {
        Supplier<GhostAI> supplier =
                registry.getOrDefault(name, registry.get("Random"));

        return supplier.get(); // ⚡ nouvelle instance à chaque appel
    }

    public Set<String> getAvailableAIs() {
        return registry.keySet();
    }
}