package com.pacman.engine.model;

import lombok.Getter;

public class GhostConfig {
    @Getter
    public final String color;
    @Getter
    public final String aiType;

    public GhostConfig(String col, String ai){
        color=col;
        aiType=ai;
    }
}
