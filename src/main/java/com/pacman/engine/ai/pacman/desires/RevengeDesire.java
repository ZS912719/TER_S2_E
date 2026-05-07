package com.pacman.engine.ai.pacman.desires;

import com.pacman.engine.ai.pacman.qlearning.QState;
import com.pacman.engine.model.Direction;

/**
 * Desire to hunt and eat ghosts when Pacman is powered.
 */
public class RevengeDesire implements Desire {

    @Override
    public DesireType getType() {
        return DesireType.REVENGE;
    }

    @Override
    public double evaluateReward(QState oldState, QState newState, Direction action) {
        double reward = -0.1; // Slight step penalty to encourage quick hunting
        
        // Strong positive feedback for aggressively moving towards the closest ghost
        if (action != null && action.equals(oldState.closestGhostDirection())) {
            reward += 5.0; 
        } else if (action != null && action.equals(oldState.closestCoinDirection())) {
            // Small secondary reward for eating coins if a ghost isn't immediately on the current path
            reward += 0.5;
        }
        
        return reward;
    }
}