package com.pacman.engine.ai.pacman.desires;

import com.pacman.engine.ai.pacman.qlearning.QState;
import com.pacman.engine.model.Direction;

/**
 * Desire to hunt and eat ghosts when Pacman is powered.
 */
public class RevengeDesire implements Desire {

    // private static final int MAX_CHASE_DISTANCE = 12;

    @Override
    public DesireType getType() {
        return DesireType.REVENGE;
    }

    // @Override
    // public double evaluateReward(QState oldState, QState newState, Direction action) {
    //     if (!oldState.isPowered() || oldState.closestGhostDirection() == null) {
    //         return 0.0; 
    //     }

    //     double reward = 0.5; 
    //     int oldDist = oldState.ghostDistance();
    //     int newDist = newState.ghostDistance();

    //     if (oldDist > MAX_CHASE_DISTANCE) {
    //         if (action != null && action.equals(oldState.closestCoinDirection())) {
    //             reward += 5.0; 
    //         }
    //         reward += 0.0;
    //     }
        
    //     if (newDist < oldDist) {
    //         reward += 15.0; 
    //     } else if (newDist > oldDist) {
    //         reward -= 10.0;
    //     } else {
    //         reward -= 2.0;
    //     }

    //     if (action != null && action.equals(oldState.closestCoinDirection()) && newDist < oldDist) {
    //         reward += 2.0; 
    //     }
        
    //     if (newState != null && newState.activeGhostsCount() < oldState.activeGhostsCount()) {
    //         reward += 200.0;
    //         System.out.println("[EVENT] Pacman ASSASSINATED a ghost! Massive revenge reward applied.");
    //     }
    //     return reward;
    // }
    @Override
    public double evaluateReward(QState oldState, QState newState, Direction action) {
        if (!oldState.isPowered()) {
            return 0.0; 
        }

        double reward = 0.0;

        if (action != null && action.equals(oldState.closestCoinDirection())) {
            reward += 15.0; 
        } else {
            reward -= 5.0; 
        }
        return reward;
    }
}