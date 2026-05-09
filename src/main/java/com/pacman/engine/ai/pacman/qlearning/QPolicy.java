package com.pacman.engine.ai.pacman.qlearning;

import com.pacman.engine.ai.pacman.desires.DesireType;
import com.pacman.engine.model.Direction;

import java.util.List;
import java.util.Random;

/**
 * Responsible for Q-Learning policy execution, implementing the epsilon-greedy mechanism.
 */
public class QPolicy {
    private double epsilon; // Exploration rate (0.0 ~ 1.0)
    private final double epsilonDecay; // Decay rate for epsilon
    private final double minEpsilon; // Minimum exploration rate
    private final Random random;

    public QPolicy(double initialEpsilon, double epsilonDecay, double minEpsilon) {
        this.epsilon = initialEpsilon;
        this.epsilonDecay = epsilonDecay;
        this.minEpsilon = minEpsilon;
        this.random = new Random();
    }

    /**
     * Epsilon-greedy action selection.
     *
     * @param qTable          Current Q-Table matrix
     * @param desire          Currently active desire (Greed / Survival)
     * @param state           Current discrete state
     * @param possibleActions Valid movement directions from current node
     * @return Selected action direction
     */
    public Direction selectAction(QTable qTable, DesireType desire, QState state, List<Direction> possibleActions) {
        if (possibleActions == null || possibleActions.isEmpty()) {
            return null;
        }

        // Explore with probability epsilon
        if (random.nextDouble() < epsilon) {
            return possibleActions.get(random.nextInt(possibleActions.size()));
        } 
        // Exploit: find action with max Q-value from the table
        else {
            return qTable.getBestAction(desire, state, possibleActions);
        }
    }

    /**
     * Called at the end of each AI lifecycle or episode to gradually reduce the exploration rate.
     */
    public void decayEpsilon() {
        if (epsilon > minEpsilon) {
            epsilon *= epsilonDecay;
        }
    }
    
    public double getEpsilon() {
        return this.epsilon;
    }
}