package com.pacman.engine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class Ghost extends Entity {
    private final String name;
    private final int spawnNodeId;
    private boolean insideGhostHouse;

    private final List<Integer> initialExitPath;
    private final Queue<Integer> forcedExitPath;

    public Ghost(String name, int nodeId, Direction direction) {
        super(nodeId, direction);
        this.name = name;
        this.spawnNodeId = nodeId;
        this.insideGhostHouse = true;
        this.initialExitPath = new ArrayList<>();
        this.forcedExitPath = new ArrayDeque<>();
    }

    public String getName() {
        return name;
    }

    public int getSpawnNodeId() {
        return spawnNodeId;
    }

    public boolean isInsideGhostHouse() {
        return insideGhostHouse;
    }

    public void setInsideGhostHouse(boolean insideGhostHouse) {
        this.insideGhostHouse = insideGhostHouse;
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

    public Integer pollNextForcedExitNode() {
        return forcedExitPath.poll();
    }

    public void respawn() {
        this.nodeId = spawnNodeId;
        this.direction = Direction.LEFT;
        this.insideGhostHouse = true;

        forcedExitPath.clear();
        forcedExitPath.addAll(initialExitPath);
    }
}