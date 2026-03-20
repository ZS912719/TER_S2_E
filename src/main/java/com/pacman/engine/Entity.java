package com.pacman.engine;

public abstract class Entity {
    protected int nodeId;
    protected Direction direction;

    public Entity(int nodeId, Direction direction) {
        this.nodeId = nodeId;
        this.direction = direction;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }
}