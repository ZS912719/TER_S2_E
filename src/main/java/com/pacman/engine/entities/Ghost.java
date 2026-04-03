package com.pacman.engine.entities;

import com.pacman.engine.model.Direction;
import com.pacman.engine.ai.GhostAI;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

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
    }

    public Integer nextForcedExitNode() {
        return forcedExitPath.peek(); // Schaut nur nach, ohne zu löschen
    }
}