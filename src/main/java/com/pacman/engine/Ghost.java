package com.pacman.engine;

public class Ghost extends Entity {
    private final String name;

    public Ghost(String name, int nodeId, Direction direction) {
        super(nodeId, direction);
        this.name = name;
    }

    public String getName() {
        return name;
    }
}