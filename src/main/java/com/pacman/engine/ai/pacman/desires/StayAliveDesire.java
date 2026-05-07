package com.pacman.engine.ai.pacman.desires;

import com.pacman.engine.ai.pacman.qlearning.QState;
import com.pacman.engine.model.Direction;

public class StayAliveDesire implements Desire {

    @Override
    public DesireType getType() {
        return DesireType.SURVIVAL;
    }

    @Override
    public double evaluateReward(QState oldState, QState newState, Direction action) {
        // Neutral survival reward if Pacman is powered
        if (oldState.isPowered()) {
            return 0.0; 
        }
        
        double reward = 0.0;

        // When ghost is close
        if (oldState.isGhostClose()) {
            // Huge penalty for moving towards ghost
            if (action != null && action.equals(oldState.closestGhostDirection())) {
                reward -= 100.0; 
            } 
            // Positive feedback for increasing distance
            else if (!newState.isGhostClose()) {
                reward += 50.0; 
            } else {
                // Moderate encouragement for escaping
                reward += 5.0; 
            }
        }
        return reward;
    }
}