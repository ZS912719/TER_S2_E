package com.pacman.engine.entities;

import com.pacman.engine.model.Direction;
import lombok.Getter;
import lombok.Setter;

public class Pacman extends Entity {
    @Getter @Setter
    private boolean powered;
    @Getter
    private final int spawnNodeId;


    public Pacman(int nodeId, Direction direction) {
        super(nodeId, direction);
        this.powered = false;
        this.spawnNodeId = nodeId;
    }

    public void respawn() {
        this.nodeId = spawnNodeId;
        this.previousNodeId=spawnNodeId;
        this.direction = Direction.LEFT;
    }

}
