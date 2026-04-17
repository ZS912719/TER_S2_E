package com.pacman.engine.ai.social;

public class SocialSignal {
    private final String emitterName;
    private final int pacmanNodeId;
    private final int emitterNodeId;
    private final float ttl;

    public SocialSignal(String emitterName, int pacmanNodeId, int emitterNodeId, float ttl) {
        this.emitterName = emitterName;
        this.pacmanNodeId = pacmanNodeId;
        this.emitterNodeId = emitterNodeId;
        this.ttl = ttl;
    }

    public String getEmitterName() {
        return emitterName;
    }

    public int getPacmanNodeId() {
        return pacmanNodeId;
    }

    public int getEmitterNodeId() {
        return emitterNodeId;
    }

    public float getTtl() {
        return ttl;
    }

    public SocialSignal tick(float delta) {
        return new SocialSignal(emitterName, pacmanNodeId, emitterNodeId, ttl - delta);
    }

    public boolean isAlive() {
        return ttl > 0f;
    }
}