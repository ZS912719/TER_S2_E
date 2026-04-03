package com.pacman.engine.entities;

import com.pacman.engine.model.Direction;
import lombok.Getter;
import lombok.Setter;

public abstract class Entity {
    @Getter @Setter
    protected int nodeId;
    @Getter @Setter
    protected Direction direction;
    @Getter @Setter
    protected int previousNodeId;

    public Entity(int nodeId, Direction direction) {
        this.nodeId = nodeId;
        this.previousNodeId = nodeId;
        this.direction = direction;
    }
}