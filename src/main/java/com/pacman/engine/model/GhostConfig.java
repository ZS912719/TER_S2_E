package com.pacman.engine.model;

import com.pacman.engine.ai.core.GhostAIType;
import lombok.Getter;

public class GhostConfig {

    @Getter
    private final String color;

    @Getter
    private final GhostAIType aiType;

    public GhostConfig(String color, GhostAIType aiType) {
        this.color = color;
        this.aiType = aiType;
    }
}