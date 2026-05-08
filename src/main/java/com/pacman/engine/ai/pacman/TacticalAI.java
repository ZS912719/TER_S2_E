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

import java.io.*;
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
    private QTable qTable; 
    private final QPolicy qPolicy;
    
    // Intent library (Adheres to OCP, just put new desires into the map)
    private final Map<DesireType, Desire> desires;

    // Memory: used for Bellman reward calculation in the next step
    private QState lastState;
    private Direction lastAction;
    private Desire lastDesire;
    
    // Memory: used for hysteresis and momentum
    private int fleeCooldown = 0;
    private Direction previousAction;

    private static final String QTABLE_FILE_PATH = "qtable_memory.dat";

    public TacticalAI() {
        this.beliefBase = new BeliefBase();
        
        // Initialize Q-Learning hyperparameters
        double alpha = 0.1;  // Learning rate
        double gamma = 0.9;  // Discount factor
        
        loadQTableOrDefault(alpha, gamma);

        // Initialize epsilon-greedy strategy
        this.qPolicy = new QPolicy(1.0, 0.995, 0.05);
        
        // Register all supported desires
        this.desires = new HashMap<>();
        this.desires.put(DesireType.GREED, new GreedDesire());
        this.desires.put(DesireType.SURVIVAL, new StayAliveDesire());
        this.desires.put(DesireType.REVENGE, new RevengeDesire());
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            saveQTableToDisk();
        }));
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

            // Intrinsic Motivation (Exploration Bonus & Loop Penalty)
            List<Integer> trail = pacman.getTrackedTrail();
            boolean isLoop = false;
            
            if (trail.size() > 1) {
                List<Integer> pastTrail = trail.subList(0, trail.size() - 1);
                isLoop = pastTrail.contains(pacman.getNodeId());
            }

            if (isLoop) {
                // Escalate penalty if it loops during a chase to prevent corner traps
                if (lastDesire.getType() == DesireType.SURVIVAL) {
                    reward -= 5.0; // Panic penalty
                } else {
                    reward -= 2.0; // Standard loop penalty
                }
            } else {
                reward += 0.5; // Exploration bonus
                
                // Momentum bonus: encourage moving in straight lines, reducing zigzag oscillations
                if (lastAction != null && lastAction == previousAction) {
                    reward += 0.2;
                }
            }

            // Log the learning process for observation
            System.out.printf("[AI-Learning] Settled last action from desire %s, Reward: %.2f%n", lastDesire.getType(), reward);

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

        // Log the current intention for observation
        System.out.printf("[AI-Intention] Active desire for current step: %s%n", activeDesire.getType());

        // 4. Decision: table lookup for the best action
        Direction chosenAction = qPolicy.selectAction(
            qTable, 
            activeDesire.getType(), 
            currentState, 
            possibleActions
        );

        // 5. Memory update: prepare for the next iteration
        this.previousAction = this.lastAction;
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
            fleeCooldown = 0; // Reset cooldown
            return desires.get(DesireType.REVENGE);
        }
        
        // Hysteresis: Maintain survival mode for a few steps even if the ghost is just out of the immediate threshold
        if (state.isGhostClose()) {
            fleeCooldown = 3; // Reset cooldown when ghost is actively close
            return desires.get(DesireType.SURVIVAL);
        }
        
        // Continue fleeing if the cooldown is active to prevent intention oscillation
        if (fleeCooldown > 0) {
            fleeCooldown--;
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

    private void loadQTableOrDefault(double alpha, double gamma) {
        File file = new File(QTABLE_FILE_PATH);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                this.qTable = (QTable) ois.readObject();
                System.out.println("[TacticalAI] Successfully loaded previous memory (QTable) from disk!");
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("[TacticalAI] Failed to load memory, starting with a blank slate. Reason: " + e.getMessage());
                this.qTable = new QTable(alpha, gamma);
            }
        } else {
            this.qTable = new QTable(alpha, gamma);
        }
    }

    private void saveQTableToDisk() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(QTABLE_FILE_PATH))) {
            oos.writeObject(this.qTable);
            System.out.println("[TacticalAI] QTable memory safely saved to disk!");
        } catch (IOException e) {
            System.err.println("[TacticalAI] Failed to save memory. Reason: " + e.getMessage());
        }
    }
    
}