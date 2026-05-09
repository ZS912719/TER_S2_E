package com.pacman.engine.ai.memory;

import com.pacman.engine.model.TileType;

import java.util.*;

public class InternalMap {
    private final Map<Integer, TileType> knownTiles = new HashMap<>();
    private final Set<Integer> visited = new HashSet<>();

    public void discover(int nodeId, TileType tileType) {
        knownTiles.put(nodeId, tileType);
        visited.add(nodeId);
    }

    public boolean isKnown(int nodeId) {
        return knownTiles.containsKey(nodeId);
    }

    public Optional<TileType> getTile(int nodeId) {
        return Optional.ofNullable(knownTiles.get(nodeId));
    }

    public boolean isWalkable(int nodeId) {
        TileType type = knownTiles.getOrDefault(nodeId, TileType.UNKNOWN);
        return type == TileType.PATH;
    }

    public void merge(InternalMap other) {
        knownTiles.putAll(other.knownTiles);
        visited.addAll(other.visited);
    }

    public int knownTileCount() {
        return knownTiles.size();
    }

    public int visitedTileCount() {
        return visited.size();
    }

    public Set<Integer> getKnownNodes() {
        return Collections.unmodifiableSet(knownTiles.keySet());
    }
}