package com.pacman.engine;

public class Pacman extends Entity {
    private boolean powered;

    public Pacman(int nodeId, Direction direction) {
        super(nodeId, direction);
        this.powered = false;
    }

    public boolean isPowered() {
        return powered;
    }

    public void setPowered(boolean powered) {
        this.powered = powered;
    }
}