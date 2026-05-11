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
        double reward = -1.0; 
        
        if (action != null && action.equals(oldState.closestCoinDirection())) {
            reward += 1.1; 
        }

        if (newState != null) {
            if (newState.remainingBigCoins() < oldState.remainingBigCoins()) {
                reward += 50.0; 
                // System.out.println("[EVENT] Pacman ate a BIG COIN! Massive strategic reward applied.");
            }
            else if (newState.remainingCoins() < oldState.remainingCoins()) {
                reward += 20.0; 
                // System.out.println("[EVENT] Pacman ate a regular coin.");
            }
        }
        if (newState != null && newState.remainingCoins() == 0 && newState.remainingBigCoins() == 0) {
            reward += 1000.0;
            System.out.println("[EVENT] ALL COINS CLEARED! JACKPOT!");
        }
        return reward;
    }
}