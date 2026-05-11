package com.pacman.engine.entities;

import com.pacman.engine.ai.pacman.PacmanAI;
import com.pacman.engine.model.Direction;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

public class Pacman extends Entity {
    @Getter @Setter
    private boolean powered;
    @Getter
    private final int spawnNodeId;
    @Getter
    @Setter
    private PacmanAI pacmanAI;

    private final Deque<Integer> trackedTrail = new ArrayDeque<>();
    private static final int MAX_TRACKED_TRAIL_SIZE = 11;


    public Pacman(int spawnNodeId, Direction direction) {
        super(spawnNodeId, direction);
        this.spawnNodeId = spawnNodeId;
        this.direction = Direction.LEFT;
        trackedTrail.clear();
    }

    public void clearTrackedTrail() {
        trackedTrail.clear();
    }

    public void rememberTrailNode(int nodeId) {
        if (!trackedTrail.isEmpty() && trackedTrail.peekLast() == nodeId) {
            return;
        }

        trackedTrail.addLast(nodeId);

        while (trackedTrail.size() > MAX_TRACKED_TRAIL_SIZE) {
            trackedTrail.removeFirst();
        }
    }

    public List<Integer> getTrackedTrail() {
        return List.copyOf(trackedTrail);
    }

    public boolean hasTrackedTrail() {
        return !trackedTrail.isEmpty();
    }

    public Integer peekTrackedTarget() {
        return trackedTrail.peekFirst();
    }

    public void consumeTrackedTarget() {
        trackedTrail.pollFirst();
    }

    public void respawn() {
        this.nodeId = spawnNodeId;
        this.previousNodeId=spawnNodeId;
        this.direction = Direction.LEFT;
        this.powered = false;
        trackedTrail.clear();

        if (this.pacmanAI != null) {
            this.pacmanAI.onRespawn();
        }
    }
}
