package com.pacman.engine.ai.core;

import com.pacman.engine.ai.ghosts.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class AiRegistry {

    private final Map<GhostAIType, Supplier<GhostAI>> registry = new HashMap<>();

    public AiRegistry() {
        registry.put(GhostAIType.RANDOM, RandomMoveAI::new);
        registry.put(GhostAIType.SIMPLE_HUNTER, SimpleHunterAI::new);
        registry.put(GhostAIType.SOCIAL, SocialGhostAI::new);
        registry.put(GhostAIType.CARTOGRAPHER, CartographerAI::new);
        registry.put(GhostAIType.SWARM, SwarmAI::new);
        registry.put(GhostAIType.TRUE_GHOST, TrueGhostAI::new);
        registry.put(GhostAIType.NEURAL_AMBUSHER, NeuralAmbusherAI::new);
    }

    public GhostAI createAI(GhostAIType type) {
        Supplier<GhostAI> supplier =
                registry.getOrDefault(type, registry.get(GhostAIType.RANDOM));

        return supplier.get();
    }

    public Set<GhostAIType> getAvailableAIs() {
        return registry.keySet();
    }
}