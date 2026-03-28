package com.pacman.engine.ai;

import com.pacman.engine.model.Direction;
import com.pacman.engine.GameState;
import com.pacman.engine.model.MazeMap;
import com.pacman.engine.entities.Ghost;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class RandomMoveAI implements GhostAI{

    @Override
    public Direction getNextDirection(Ghost ghost, GameState state){
        if (ghost.isInsideGhostHouse() && ghost.hasForcedExitStep()) {
            return getDirectionForcedExit(ghost,state);
        } else {
            return getRandomValidDirection(ghost,state);
        }
    }

    private Direction getDirectionForcedExit(Ghost ghost, GameState state) {
        Integer nextNode = ghost.nextForcedExitNode();
        if (nextNode == null) return Direction.UP;

        return calculateRawDirection(ghost.getNodeId(), nextNode, state.getMazeMap());
    }

    private Direction getRandomValidDirection(Ghost ghost, GameState state) {
        List<Direction> directions = new ArrayList<>(List.of(Direction.values()));
        Collections.shuffle(directions);

        MazeMap map = state.getMazeMap();
        int currentNode = ghost.getNodeId();

        for (Direction dir : directions) {
            if (map.getNeighborInDirection(currentNode, dir) != null) {
                return dir;
            }
        }
        return ghost.getDirection();
    }

    private Direction calculateRawDirection(int start, int target, MazeMap map) {
        int sRow = map.getRow(start), sCol = map.getCol(start);
        int tRow = map.getRow(target), tCol = map.getCol(target);

        if (tRow < sRow) return Direction.UP;
        if (tRow > sRow) return Direction.DOWN;
        if (tCol < sCol) return Direction.LEFT;
        if (tCol > sCol) return Direction.RIGHT;
        return Direction.UP;
    }
}
