package com.pacman.engine;

import java.util.ArrayList;
import java.util.List;

public class GameState {
    private final MazeMap mazeMap;
    private final Pacman pacman;
    private final List<Ghost> ghosts;
    private int score;

    public GameState(MazeMap mazeMap, Pacman pacman, List<Ghost> ghosts) {
        this.mazeMap = mazeMap;
        this.pacman = pacman;
        this.ghosts = new ArrayList<>(ghosts);
        this.score = 0;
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

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        this.score += points;
    }
}