package com.pacman.engine.ai.core;

import com.pacman.engine.ai.ghosts.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class AiRegistry {

    private final Map<String, Supplier<GhostAI>> registry = new HashMap<>();

    public AiRegistry() {
        registry.put("RANDOM", RandomMoveAI::new);
        registry.put("SIMPLE_HUNTER", SimpleHunterAI::new);
        registry.put("SOCIAL", SocialGhostAI::new);
        registry.put("CARTOGRAPHER", CartographerAI::new);
        registry.put("SWARM", SwarmAI::new);
        registry.put("TRUE_GHOST", TrueGhostAI::new);
        registry.put("NEURAL_AMBUSHER", NeuralAmbusherAI::new);
    }

    public GhostAI createAI(String type) {
        Supplier<GhostAI> supplier =
                registry.getOrDefault(type, registry.get("RANDOM"));

        return supplier.get();
    }

    public Set<String> getAvailableAIs() {
        return registry.keySet();
    }
}
