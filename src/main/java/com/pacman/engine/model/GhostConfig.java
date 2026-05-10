package com.pacman.engine.model;

import lombok.Getter;

@Getter
public class GhostConfig {

    private final String color;
    private final String aiType;

    public GhostConfig(String color, String aiType) {
        this.color = color;
        this.aiType = aiType;
    }
}
