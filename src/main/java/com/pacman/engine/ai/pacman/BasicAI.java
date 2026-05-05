package com.pacman.engine.ai.pacman;

import com.pacman.engine.model.Direction;
import com.pacman.engine.GameState;
import com.pacman.engine.entities.Pacman;


public class BasicAI implements PacmanAI {
    
    @Override
    public Direction getNextDirection(Pacman pacman, GameState state) {
        int currentNode = pacman.getNodeId();
        Direction currentDir = pacman.getDirection();
        
        Integer next = state.getMazeMap().getNeighborInDirection(currentNode, currentDir);
        if (next != null) {
            return currentDir;
        }
        return currentDir;
    }

}
