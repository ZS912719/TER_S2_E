package com.pacman.engine.ai.pacman.qlearning;

import com.pacman.engine.ai.pacman.desires.DesireType;
import com.pacman.engine.model.Direction;

import lombok.Getter;
import lombok.Setter;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Core Q-Table implementation for Q-Learning.
 * Maintains a multidimensional matrix: DesireType -> QState -> Direction -> Q-Value (Double)
 */
public class QTable implements Serializable {
    private static final long serialVersionUID = 4L;

    @Setter
    @Getter
    private double alpha; // Learning Rate: determines the weight of new information
    private double gamma; // Discount Factor: determines the importance of future rewards

    // Core storage structure, segregated by DesireType
    private final Map<DesireType, Map<QState, Map<Direction, Double>>> table;

    public QTable(double alpha, double gamma) {
        this.alpha = alpha;
        this.gamma = gamma;
        this.table = new HashMap<>();
    }

    /**
     * Retrieves a specific Q-Value. Returns 0.0 if not yet explored.
     */
    public double getQValue(DesireType desire, QState state, Direction action) {
        return table.getOrDefault(desire, Map.of())
                .getOrDefault(state, Map.of())
                .getOrDefault(action, 0.0);
    }

    private void setQValue(DesireType desire, QState state, Direction action, double value) {
        table.computeIfAbsent(desire, k -> new HashMap<>())
                .computeIfAbsent(state, k -> new HashMap<>())
                .put(action, value);
    }

    /**
     * Updates the Q-Value using the Bellman Equation.
     * Formula: Q(s, a) = Q(s, a) + alpha * [R + gamma * max(Q(s', a')) - Q(s, a)]
     *
     * @param desire   Current Desire
     * @param oldState State before taking the action (s)
     * @param action   Action taken (a)
     * @param newState State after taking the action (s')
     * @param reward   Reward from the environment (R)
     * @param possibleNextActions Valid next actions in the new state
     */
    public void updateQValue(DesireType desire, QState oldState, Direction action, QState newState, double reward, List<Direction> possibleNextActions) {
        double oldQ = getQValue(desire, oldState, action);
        double maxNextQ = 0.0;
        if (newState != null) {
            maxNextQ = getMaxQValue(desire, newState, possibleNextActions);
        }

        // Core Bellman Equation iteration
        double newQ = oldQ + alpha * (reward + gamma * maxNextQ - oldQ);
        
        setQValue(desire, oldState, action, newQ);
    }

    private double getMaxQValue(DesireType desire, QState state, List<Direction> possibleActions) {
        if (possibleActions == null || possibleActions.isEmpty()) {
            return 0.0;
        }
        return possibleActions.stream()
                .mapToDouble(action -> getQValue(desire, state, action))
                .max()
                .orElse(0.0);
    }

    public Direction getBestAction(DesireType desire, QState state, List<Direction> possibleActions) {
        if (possibleActions == null || possibleActions.isEmpty()) return null;

        Direction bestAction = possibleActions.get(0);
        double maxQ = -Double.MAX_VALUE;

        for (Direction action : possibleActions) {
            double q = getQValue(desire, state, action);
            if (q > maxQ) {
                maxQ = q;
                bestAction = action;
            }
        }
        return bestAction;
    }

    // /**
    //  * Serializes and saves the current Q-Table knowledge base to disk.
    //  * 
    //  * @param filepath File path to save, e.g., "qtable_knowledge.dat"
    //  */
    // public void saveKnowledge(String filepath) {
    //     try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filepath))) {
    //         oos.writeObject(this.table);
    //         System.out.println("[TacticalAI] Q-Table successfully saved to: " + filepath);
    //     } catch (IOException e) {
    //         System.err.println("[TacticalAI] Failed to save Q-Table: " + e.getMessage());
    //         e.printStackTrace();
    //     }
    // }

    // /**
    //  * Loads historical Q-Table knowledge base from disk.
    //  * 
    //  * @param filepath File path to load from
    //  */
    // @SuppressWarnings("unchecked")
    // public void loadKnowledge(String filepath) {
    //     File file = new File(filepath);
    //     if (!file.exists()) {
    //         System.out.println("[TacticalAI] No existing knowledge base found at " + filepath + ". Starting fresh.");
    //         return;
    //     }
    //     try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
    //         Map<DesireType, Map<QState, Map<Direction, Double>>> loadedTable = 
    //                 (Map<DesireType, Map<QState, Map<Direction, Double>>>) ois.readObject();
    //         this.table.clear();
    //         this.table.putAll(loadedTable);
    //         System.out.println("[TacticalAI] Q-Table loaded successfully. Ready to hunt!");
    //     } catch (IOException | ClassNotFoundException e) {
    //         System.err.println("[TacticalAI] Failed to load Q-Table: " + e.getMessage());
    //         e.printStackTrace();
    //     }
    // }
}