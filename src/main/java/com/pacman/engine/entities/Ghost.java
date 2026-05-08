package com.pacman.engine.entities;

import com.pacman.engine.ai.ghost.GhostAI;
import com.pacman.engine.model.Direction;
import com.pacman.engine.ai.ghost.GhostAI;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

public class Ghost extends Entity {
    @Getter
    private final String name;
    @Getter
    private final int spawnNodeId;
    @Getter @Setter
    private boolean insideGhostHouse;
    @Getter @Setter
    private GhostAI AI;

    private final List<Integer> initialExitPath;
    private final Queue<Integer> forcedExitPath;
    private final Deque<Integer> trackedTrail = new ArrayDeque<>();
    private static final int MAX_TRACKED_TRAIL_SIZE = 8;

    public Ghost(String name, int nodeId, Direction direction) {
        super(nodeId, direction);
        this.name = name;
        this.spawnNodeId = nodeId;
        this.insideGhostHouse = true;
        this.initialExitPath = new ArrayList<>();
        this.forcedExitPath = new ArrayDeque<>();
    }


    public void setForcedExitPath(List<Integer> path) {
        initialExitPath.clear();
        initialExitPath.addAll(path);

        forcedExitPath.clear();
        forcedExitPath.addAll(path);
    }

    public boolean hasForcedExitStep() {
        return !forcedExitPath.isEmpty();
    }

    public void pollNextForcedExitNode() {
        forcedExitPath.poll();
    }

    public void respawn() {
        this.nodeId = spawnNodeId;
        this.previousNodeId=spawnNodeId;
        this.direction = Direction.LEFT;
        this.insideGhostHouse = true;

        forcedExitPath.clear();
        forcedExitPath.addAll(initialExitPath);
        trackedTrail.clear();
    }

    public Integer nextForcedExitNode() {
        return forcedExitPath.peek(); // Schaut nur nach, ohne zu löschen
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
}