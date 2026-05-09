package com.pacman.engine.ai.pacman.desires;

import java.util.List;

import com.pacman.engine.ai.pacman.qlearning.QState;
import com.pacman.engine.entities.Pacman;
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

    default double calculateCombinedReward(Pacman pacman, QState oldState, QState newState, Direction action, Direction previousAction) {
   
        double reward = evaluateReward(oldState, newState, action);

        List<Integer> trail = pacman.getTrackedTrail();
        boolean isLoop = false;
        
        if (trail.size() > 1) {
            List<Integer> pastTrail = trail.subList(0, trail.size() - 1);
            isLoop = pastTrail.contains(pacman.getNodeId());
        }

        if (isLoop) {
            if (this.getType() == DesireType.SURVIVAL) {
                reward -= 5.0;
            } else {
                reward -= 2.0;
            }
        } else {
            reward += 0.5;
            
            if (action != null && action == previousAction) {
                reward += 0.2;
            }
        }

        if (action != null && previousAction != null && action == previousAction.getOpposite()) {
            if (this.getType() == DesireType.SURVIVAL) {
                reward -= 8.0;
            } else {
                reward -= 3.0;
            }
        }

        return reward;
    }
}