package com.pacman.engine.ai.pacman.desires;

import com.pacman.engine.ai.pacman.qlearning.QState;
import com.pacman.engine.model.Direction;

public class GreedDesire implements Desire {

    @Override
    public DesireType getType() {
        return DesireType.GREED;
    }

    @Override
    public double evaluateReward(QState oldState, QState newState, Direction action) {
        double reward = -0.1; // Slight step penalty
        
        // Positive feedback if moving towards the closest coin
        if (action != null && action.equals(oldState.closestCoinDirection())) {
            reward += 1.0; 
        }
        
        return reward;
    }
}