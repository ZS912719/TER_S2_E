// path: com/pacman/engine/ai/pacman/qlearning/QPolicy.java
package com.pacman.engine.ai.pacman.qlearning;

import com.pacman.engine.ai.pacman.desires.DesireType;
import com.pacman.engine.model.Direction;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Random;

/**
 * Responsible for Q-Learning policy execution, implementing the epsilon-greedy mechanism.
 */
public class QPolicy {
    @Getter
    @Setter
    private double epsilon; // Exploration rate (0.0 ~ 1.0)
    private final double epsilonDecay; // Decay rate for epsilon
    private final double minEpsilon; // Minimum exploration rate
    private final Random random;

    // 🌟 新增：记录上一步的动作，用于在推理期保持物理惯性
    private Direction lastAction = null;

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
     * @param isTrainingMode
     * @return Selected action direction
     */
    public Direction selectAction(QTable qTable, DesireType desire, QState state, List<Direction> possibleActions, boolean isTrainingMode) {
        if (possibleActions == null || possibleActions.isEmpty()) {
            return null;
        }

        Direction selectedAction = null;

        // Explore with probability epsilon
        if (random.nextDouble() < epsilon) {
            selectedAction = possibleActions.get(random.nextInt(possibleActions.size()));
        } 
        // Exploit: find action with max Q-value from the table, WITH INERTIA FILTER
        else {
            double maxQValue = -Double.MAX_VALUE;

            for (Direction action : possibleActions) {
                double qValue = qTable.getQValue(desire, state, action);

                if (!isTrainingMode && lastAction != null) {
                    if (isOpposite(action, lastAction)) {
                        if (!state.isCornered() && !state.isGhostClose()) {
                            qValue -= 1000.0; 
                        }
                    }
                }
                if (qValue > maxQValue) {
                    maxQValue = qValue;
                    selectedAction = action;
                }
            }

            if (selectedAction == null) {
                selectedAction = possibleActions.get(0);
            }
        }

        this.lastAction = selectedAction;
        
        return selectedAction;
    }

    /**
     * Called at the end of each AI lifecycle or episode to gradually reduce the exploration rate.
     */
    public void decayEpsilon() {
        if (epsilon > minEpsilon) {
            epsilon *= epsilonDecay;
        }
    }

    private boolean isOpposite(Direction d1, Direction d2) {
        if (d1 == null || d2 == null) return false;
        return switch (d1) {
            case UP -> d2 == Direction.DOWN;
            case DOWN -> d2 == Direction.UP;
            case LEFT -> d2 == Direction.RIGHT;
            case RIGHT -> d2 == Direction.LEFT;
        };
    }
}