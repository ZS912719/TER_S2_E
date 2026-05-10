package com.pacman.engine.ai.pacman;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class PacmanAIRegistry {

    private final Map<String, Supplier<PacmanAI>> registry = new HashMap<>();

    public PacmanAIRegistry() {
        // Register all available Pacman AIs
        registry.put("Basic", BasicAI::new);
        registry.put("Tactical", TacticalAI::new);
        registry.put("Random", RandomPacmanAI::new);
        registry.put("Greedy",GreedyPacmanAI::new);
        registry.put("Survival", SurvivalPacmanAI::new);
        registry.put("Lurer",StrategicLurerPacmanAI::new);
        registry.put("Commander",ZoningCommanderPacmanAI::new );
    }

    public PacmanAI createAI(String name) {
        Supplier<PacmanAI> supplier = registry.get(name);
        if (supplier != null) {
            return supplier.get();
        }
        return new RandomPacmanAI(); // Default
    }

    public Set<String> getAvailableAIs() {
        return registry.keySet();
    }
}
