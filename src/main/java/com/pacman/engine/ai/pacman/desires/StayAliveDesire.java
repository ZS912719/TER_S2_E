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
        if (oldState.isPowered() || oldState.closestGhostDirection() == null) {
        return 0.0; 
        }

        double reward = 0.0;
        int oldDist = oldState.ghostDistance();
        int newDist = newState.ghostDistance();

        if (newDist > oldDist) {
            reward +=1.0; 
        } else if (newDist < oldDist) {
            reward -=15.0; 
        } else {
            reward +=0.1; 
        }

        if (action != null && action.equals(oldState.closestCoinDirection())) {
            reward += 3.0; 
            if (newDist < oldDist) {
                reward += 10.0; 
                System.out.println("[Tactical] Pacman executes a brave breakout maneuver!");
            }
        }

        if (!oldState.isCornered() && newState.isCornered()) {
            reward -= 50.0; 
            System.out.println("[Tactical] WARNING: Walked into a pincer trap!");
        }

        if (oldState.isCornered() && !newState.isCornered()) {
            reward += 30.0;
        }
        
        return reward;
    }
}