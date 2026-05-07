package com.pacman.engine.ai.pacman.desires;

import java.util.List;

import com.pacman.engine.ai.pacman.qlearning.QState;
import com.pacman.engine.model.Direction;

/**
 * BDI Desire interface, also acting as a Reward Shaper for Q-Learning.
 * Strictly follows SOLID principles.
 */
public interface Desire {
    
    DesireType getType();

    /**
     * Dynamic reward evaluation function (pure function).
     *
     * @param oldState State before taking action
     * @param newState State after taking action
     * @param action   Action taken
     * @return Reward value for this specific Desire
     */
    double evaluateReward(QState oldState, QState newState, Direction action);
}