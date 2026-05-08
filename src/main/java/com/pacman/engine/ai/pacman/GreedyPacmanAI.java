package com.pacman.engine.ai.pacman;

import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.GameState;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class GreedyPacmanAI implements PacmanAI {

    private final ExplorerLogic explorerLogic = new ExplorerLogic();

    @Override
    public Direction getNextDirection(Pacman pacman, GameState gameState) {
        int startNode = pacman.getNodeId();
        MazeMap maze = gameState.getMazeMap();

        explorerLogic.updateMemory(startNode, maze, gameState);

        int nextNode = explorerLogic.findNextStep(startNode, maze);

        if (nextNode == -1) {
            return pacman.getDirection();
        }

        return getDirectionToNode(startNode, nextNode, maze.getWidth());
    }

    private Direction getDirectionToNode(int from, int to, int width) {
        // Standard moves
        if (to == from - 1) return Direction.LEFT;
        if (to == from + 1) return Direction.RIGHT;
        if (to == from - width) return Direction.UP;
        if (to == from + width) return Direction.DOWN;


        boolean isAtLeftEdge = from % width == 0;
        boolean isAtRightEdge = from % width == width - 1;

        if (isAtLeftEdge && to == from + width - 1) {
            return Direction.LEFT;
        }
        if (isAtRightEdge && to == from - (width - 1)) {
            return Direction.RIGHT;
        }

        return null;
    }
}
