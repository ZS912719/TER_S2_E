package com.pacman.engine;

import java.util.*;

public class GameState {
    private final MazeMap mazeMap;
    private final Pacman pacman;
    private final int pacmanSpawnNode;
    private final List<Ghost> ghosts;

    private final Set<Integer> coins;
    private final Set<Integer> bigCoins;
    private int collectedCoinsCount;
    private float powerModeTimer;

    public GameState(MazeMap mazeMap,
                     Pacman pacman,
                     List<Ghost> ghosts,
                     Set<Integer> coins,
                     Set<Integer> bigCoins) {
        this.mazeMap = mazeMap;
        this.pacman = pacman;
        this.ghosts = new ArrayList<>(ghosts);
        this.coins = new HashSet<>(coins);
        this.bigCoins = new HashSet<>(bigCoins);
        this.collectedCoinsCount = 0;
        this.powerModeTimer = 0f;
        this.pacmanSpawnNode = pacman.getNodeId();
    }

    public MazeMap getMazeMap() {
        return mazeMap;
    }

    public Pacman getPacman() {
        return pacman;
    }

    public List<Ghost> getGhosts() {
        return ghosts;
    }

    public Set<Integer> getCoins() {
        return Collections.unmodifiableSet(coins);
    }

    public Set<Integer> getBigCoins() {
        return Collections.unmodifiableSet(bigCoins);
    }

    public int getCollectedCoinsCount() {
        return collectedCoinsCount;
    }

    public boolean hasCoin(int nodeId) {
        return coins.contains(nodeId);
    }

    public boolean hasBigCoin(int nodeId) {
        return bigCoins.contains(nodeId);
    }

    public void collectCoin(int nodeId) {
        if (coins.remove(nodeId)) {
            collectedCoinsCount++;
        }
    }

    public void collectBigCoin(int nodeId) {
        if (bigCoins.remove(nodeId)) {
            collectedCoinsCount++;
            activatePowerMode(8f); // 8 secondes, à ajuster
        }
    }

    public void activatePowerMode(float durationSeconds) {
        powerModeTimer = durationSeconds;
        pacman.setPowered(true);
    }

    public void update(float delta) {
        if (powerModeTimer > 0f) {
            powerModeTimer -= delta;
            if (powerModeTimer <= 0f) {
                powerModeTimer = 0f;
                pacman.setPowered(false);
            }
        }
    }

    public boolean areGhostsEdible() {
        return pacman.isPowered();
    }

    public int getPacmanSpawnNode() {
        return pacmanSpawnNode;
    }

    public void respawnPacman() {
        pacman.setNodeId(pacmanSpawnNode);
        pacman.setDirection(Direction.LEFT);
        pacman.setPowered(false);
        powerModeTimer = 0f;
    }
}