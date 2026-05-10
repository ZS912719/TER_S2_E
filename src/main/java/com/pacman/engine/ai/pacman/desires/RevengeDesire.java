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
        double reward = 0.5; 

        if (action != null && action.equals(oldState.closestGhostDirection())) {
            reward += 5.0;
        }

        if (newState != null && newState.activeGhostsCount() < oldState.activeGhostsCount()) {
            reward += 200.0;
            System.out.println("[EVENT] Pacman ASSASSINATED a ghost! Massive revenge reward applied.");
        }

        return reward;
    }   
}