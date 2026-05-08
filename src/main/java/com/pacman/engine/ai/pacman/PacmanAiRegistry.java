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
        registry.put("Greedy",GreedyPacmanAI::new);
        registry.put("Survival", SurvivalPacmanAI::new);
        registry.put("Lurer",StrategicLurerPacmanAI::new);
        registry.put("Commander",ZoningCommanderPacmanAI::new );
    }

    public PacmanAI createAI(String name) {
        Supplier<PacmanAI> supplier = registry.get(name);
        return (supplier != null) ? supplier.get() : null;
    }

    public Set<String> getAvailableAIs() {
        return registry.keySet();
    }
}