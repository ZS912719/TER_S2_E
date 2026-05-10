package com.pacman.engine.entities;

import com.pacman.engine.ai.memory.InternalMap;
import com.pacman.engine.ai.memory.PacmanBeliefMap;
import com.pacman.engine.model.Direction;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.model.GhostConfig;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
public class Ghost extends Entity {
    private final String name;
    private final int spawnNodeId;
    @Setter
    private boolean insideGhostHouse;
    @Setter
    private GhostAI AI;
    private final GhostConfig config;

    private final List<Integer> initialExitPath;
    private final Queue<Integer> forcedExitPath;
    private final Deque<Integer> trackedTrail = new ArrayDeque<>();
    private static final int MAX_TRACKED_TRAIL_SIZE = 8;
    @Setter
    private Integer lastKnownPacmanNode = null;

    @Setter
    private int ticksSincePacmanSeen = Integer.MAX_VALUE;
    private final Deque<Integer> recentNodes = new ArrayDeque<>();
    private static final int MAX_RECENT_NODES = 36;
    private final InternalMap internalMap = new InternalMap();
    private final PacmanBeliefMap beliefMap = new PacmanBeliefMap();
    @Setter
    private boolean phasing = false;
    @Setter
    private int phasingCooldown = 0;
    @Setter
    private int phasingDuration = 0;


    public Ghost(String name, int nodeId, Direction direction, GhostConfig config) {
        super(nodeId, direction);
        this.name = name;
        this.spawnNodeId = nodeId;
        this.insideGhostHouse = true;
        this.initialExitPath = new ArrayList<>();
        this.forcedExitPath = new ArrayDeque<>();
        this.config = config;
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
        this.lastKnownPacmanNode = null;
        this.ticksSincePacmanSeen = Integer.MAX_VALUE;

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

    public void rememberRecentNode(int nodeId) {
        recentNodes.addLast(nodeId);

        while (recentNodes.size() > MAX_RECENT_NODES) {
            recentNodes.removeFirst();
        }
    }

    public boolean wasRecentlyVisited(int nodeId) {
        return recentNodes.contains(nodeId);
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

    public InternalMap getInternalMap() {
        return internalMap;
    }
    public PacmanBeliefMap getBeliefMap() { return beliefMap; }

    public String getAiType() {
        return config.getAiType();
    }

}
