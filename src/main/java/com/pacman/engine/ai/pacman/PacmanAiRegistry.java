package com.pacman.engine.ai.pacman;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class PacmanAiRegistry {
    private final Map<String, Supplier<PacmanAI>> registry = new HashMap<>();

    public PacmanAiRegistry() {
        registry.put("Human", () -> null);
        registry.put("Baseline", BaselinePacmanAI::new);
        registry.put("Random", RandomPacmanAI::new);
    }

    public PacmanAI createAI(String name) {
        Supplier<PacmanAI> supplier = registry.get(name);
        return (supplier != null) ? supplier.get() : null;
    }

    public Set<String> getAvailableAIs() {
        return registry.keySet();
    }
}