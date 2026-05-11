package com.pacman.engine;

import com.pacman.engine.ai.social.SocialBoard;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;
import lombok.Getter;
import lombok.Setter;

import java.util.*;
@Getter
public class GameState {
    @Getter @Setter
    private MazeMap mazeMap;
    @Getter
    private final Pacman pacman;
    @Getter @Setter
    private int pacmanSpawnNode;
    @Getter
    private final List<Ghost> ghosts;

    @Getter
    private int lives = 3;
@Getter
private int powerPelletsEatenCount;
    private final Set<Integer> coins;
    private final Set<Integer> bigCoins;
    @Getter
    private int ghostsEatenCount;
    @Getter
    private int collectedCoinsCount;
    private float powerModeTimer;

    private final Deque<Integer> pacmanTrail = new ArrayDeque<>();
    private static final int MAX_TRAIL_SIZE = 20;

    private final SocialBoard socialBoard = new SocialBoard();
    private final Set<Integer> visitedNodesByPacman;
    private final Set<Integer> visitedNodesByGhosts;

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
        this.ghostsEatenCount = 0;
        this.collectedCoinsCount = 0;
        this.powerModeTimer = 0f;
        this.pacmanSpawnNode = pacman.getNodeId();
        this.visitedNodesByPacman = new HashSet<>();
        this.visitedNodesByGhosts = new HashSet<>();
    }

    public Set<Integer> getCoins() {
        return Collections.unmodifiableSet(coins);
    }

    public Set<Integer> getBigCoins() {
        return Collections.unmodifiableSet(bigCoins);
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
            activatePowerMode(8f); // 8 secondes, to adjust
        }
    }

    public void incrementGhostsEatenCount() {
        ghostsEatenCount++;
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
        socialBoard.update(delta);
    }

    public boolean areGhostsEdible() {
        return pacman.isPowered();
    }

    public void respawnPacman() {
        pacman.setNodeId(pacmanSpawnNode);
        pacman.setPreviousNodeId(pacmanSpawnNode);
        pacman.setDirection(Direction.LEFT);
        pacman.setPowered(false);
        powerModeTimer = 0f;

        clearPacmanTrail();
        recordPacmanTrail(pacmanSpawnNode);
    }
    public void replaceItems(Set<Integer> newCoins, Set<Integer> newBigCoins) {
        this.coins.clear();
        this.coins.addAll(newCoins);
        this.bigCoins.clear();
        this.bigCoins.addAll(newBigCoins);
    }

    public void recordPacmanTrail(int nodeId) {
        if (!pacmanTrail.isEmpty() && pacmanTrail.peekLast() == nodeId) {
            return;
        }
        visitedNodesByPacman.add(nodeId);

        pacmanTrail.addLast(nodeId);

        while (pacmanTrail.size() > MAX_TRAIL_SIZE) {
            pacmanTrail.removeFirst();
        }
    }
    
    public void recordGhostTrail(int nodeId) {
        visitedNodesByGhosts.add(nodeId);
    }

    public List<Integer> getPacmanTrail() {
        return List.copyOf(pacmanTrail);
    }

    public void clearPacmanTrail() {
        pacmanTrail.clear();
        visitedNodesByPacman.clear();
    }

    public Set<Integer> getVisitedNodesByPacman() {
        return Collections.unmodifiableSet(visitedNodesByPacman);
    }
    
    public Set<Integer> getVisitedNodesByGhosts() {
        return Collections.unmodifiableSet(visitedNodesByGhosts);
    }

    public SocialBoard getSocialBoard() {
        return socialBoard;
    }

    public boolean isWin(){
        return coins.isEmpty() && bigCoins.isEmpty();
    }

    public boolean isLoss(){
        return lives <=0;
    }

    public void loseLife(){
        lives--;
    }

    public void resetLives(){
        this.lives = 3;
    }

    public  void incrementPowerPellets(){powerPelletsEatenCount++;}
}
