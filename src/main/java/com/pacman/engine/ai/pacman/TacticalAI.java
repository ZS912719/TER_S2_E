package com.pacman.engine.ai.pacman;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.ai.pacman.beliefs.BeliefBase;
import com.pacman.engine.ai.pacman.desires.Desire;
import com.pacman.engine.ai.pacman.desires.DesireType;
import com.pacman.engine.ai.pacman.desires.GreedDesire;
import com.pacman.engine.ai.pacman.desires.StayAliveDesire;
import com.pacman.engine.ai.pacman.desires.RevengeDesire;
import com.pacman.engine.ai.pacman.qlearning.QPolicy;
import com.pacman.engine.ai.pacman.qlearning.QState;
import com.pacman.engine.ai.pacman.qlearning.QTable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hybrid Tactical AI (BDI + Q-Learning).
 * Coordinates perception (Belief), intention weighting (Desire), and RL action selection (Q-Policy).
 */
public class TacticalAI implements PacmanAI {

    private final BeliefBase beliefBase;
    private final QTable qTable;
    private final QPolicy qPolicy;
    
    // Intent library (Adheres to OCP, just put new desires into the map)
    private final Map<DesireType, Desire> desires;

    // Memory: used for Bellman reward calculation in the next step
    private QState lastState;
    private Direction lastAction;
    private Desire lastDesire;

    public TacticalAI() {
        this.beliefBase = new BeliefBase();
        
        // Initialize Q-Learning hyperparameters
        double alpha = 0.1;  // Learning rate
        double gamma = 0.9;  // Discount factor
        this.qTable = new QTable(alpha, gamma);
        
        // Initialize epsilon-greedy strategy
        this.qPolicy = new QPolicy(1.0, 0.995, 0.05);
        
        // Register all supported desires
        this.desires = new HashMap<>();
        this.desires.put(DesireType.GREED, new GreedDesire());
        this.desires.put(DesireType.SURVIVAL, new StayAliveDesire());
        this.desires.put(DesireType.REVENGE, new RevengeDesire());
    }

    /**
     * AI decision entry function: called on every game update.
     * 
     * @param pacman Current Pacman entity
     * @param state  Current macro game environment
     * @return Decided next direction
     */
    public Direction getNextDirection(Pacman pacman, GameState state) {
        // 1. Perception and abstraction: reduce dimensionality via BeliefBase
        QState currentState = beliefBase.extractDiscreteState(state);
        
        // Get all valid movement directions from the current node
        List<Direction> possibleActions = getLegalActions(pacman, state);

        // 2. Settlement and learning: update past decision value via Bellman equation (TD-Learning)
        if (lastState != null && lastAction != null && lastDesire != null) {
            double reward = lastDesire.evaluateReward(lastState, currentState, lastAction);
            qTable.updateQValue(
                lastDesire.getType(), 
                lastState, 
                lastAction, 
                currentState, 
                reward, 
                possibleActions
            );
        }

        // 3. Trade-off: trigger highest priority Desire based on current environment
        Desire activeDesire = selectActiveDesire(currentState);

        // 4. Decision: table lookup for the best action
        Direction chosenAction = qPolicy.selectAction(
            qTable, 
            activeDesire.getType(), 
            currentState, 
            possibleActions
        );

        // 5. Memory update: prepare for the next iteration
        this.lastState = currentState;
        this.lastAction = chosenAction;
        this.lastDesire = activeDesire;

        return chosenAction;
    }

    /**
     * Dynamic desire switcher
     */
    private Desire selectActiveDesire(QState state) {
        // Hunt ghosts if powered
        if (state.isPowered()) {
            return desires.get(DesireType.REVENGE);
        }
        // Maximize survival priority when in danger
        if (state.isGhostClose()) {
            return desires.get(DesireType.SURVIVAL);
        }
        // Otherwise, greedily eat dots
        return desires.get(DesireType.GREED);
    }

    /**
     * Get current valid action directions
     */
    private List<Direction> getLegalActions(Pacman pacman, GameState state) {
        List<Direction> legalActions = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            // Check if target direction has a connected neighbor node via MazeMap
            if (state.getMazeMap().getNeighborInDirection(pacman.getNodeId(), dir) != null) {
                legalActions.add(dir);
            }
        }
        return legalActions;
    }
    
}