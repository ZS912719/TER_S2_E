package com.pacman.engine.ai.pacman;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class PacmanAIRegistry {

    private final Map<String, Supplier<PacmanAI>> registry = new HashMap<>();

    public PacmanAIRegistry() {
        // Register all available Pacman AIs
        registry.put("Human", () -> null);
        registry.put("Basic", BasicAI::new);
        registry.put("Tactical", TacticalAI::new);
        registry.put("Random", RandomPacmanAI::new);
        registry.put("Greedy",GreedyPacmanAI::new);
        registry.put("Survival", SurvivalPacmanAI::new);
        registry.put("Lurer",StrategicLurerPacmanAI::new);
        registry.put("Commander",ZoningCommanderPacmanAI::new );
    }

    /**
     * Creates a new instance of the specified Pacman AI.
     * Defaults to "Human" if the given name is not found in the registry.
     *
     * @param name The name of the AI type to instantiate.
     * @return A new instance of a class implementing PacmanAI.
     */
    public PacmanAI createAI(String name) {
        Supplier<PacmanAI> supplier = registry.getOrDefault(name, registry.get("Human"));
        return supplier.get();
    }

    /**
     * Retrieves the set of all registered Pacman AI names.
     *
     * @return A Set of available AI names as Strings.
     */
    public Set<String> getAvailableAIs() {
        return registry.keySet();
    }
}
