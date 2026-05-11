package com.pacman.engine.ai.pacman.beliefs;

import com.pacman.engine.GameState;
import com.pacman.engine.ai.pacman.qlearning.QState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Belief layer in the BDI architecture.
 * Translates the complex continuous game state into AI-evaluable discrete abstractions.
 */
public class BeliefBase {

    /**
     * Extracts discrete features from the current game state.
     * Pure function, no side effects on GameState.
     *
     * @param state Macro game state
     * @param isFleeing Current fleeing status
     * @return QState object tailored for Tabular Q-Learning
     */
    public QState extractDiscreteState(GameState state, boolean isFleeing) {
        int pacmanNode = state.getPacman().getNodeId();

        // Collect ghosts that are actively roaming (ignoring those in the ghost house)
        Set<Integer> activeGhosts = state.getGhosts().stream()
                .filter(g -> !g.isInsideGhostHouse())
                .map(Ghost::getNodeId)
                .collect(Collectors.toSet());

        int activeGhostsCount = activeGhosts.size();
        BFSResult ghostResult = findClosestTarget(state, pacmanNode, activeGhosts);
        Direction ghostDir = ghostResult != null ? ghostResult.direction() : null;
        int ghostDist = ghostResult != null ? ghostResult.distance() : 99;
        
        // Trigger survival instincts if a ghost is dangerously close
        boolean ghostClose = ghostDist <= 4;

        // Advanced topology radar: check if Pacman is trapped by multiple ghosts (Pincer attack)
        boolean isCornered = isPacmanCornered(state, pacmanNode, activeGhosts);

        boolean actualPowered = state.getPacman().isPowered();
        boolean brainPowered = actualPowered;
        
        if (actualPowered) {
            // Retrieve the remaining power mode time in seconds from GameState
            float remainingSeconds = state.getPowerModeTimer(); 
            
            // Fake vulnerability in the last 2.0 seconds to force Pacman to evacuate the Ghost base
            // and avoid being surrounded by respawning ghosts when the power fades.
            if (remainingSeconds <= 2.0f) {
                brainPowered = false; 
            }
        }

        Set<Integer> targetNodes = new HashSet<>(state.getCoins());
        
        // BigCoins are strictly used as emergency breakout tools.
        // Only reveal them to the radar if Pacman is cornered or no regular coins are left.
        if (isCornered || targetNodes.isEmpty()) {
            targetNodes.addAll(state.getBigCoins());
        }

        BFSResult coinResult = null;
        int totalTargetsCount = targetNodes.size();

        if (totalTargetsCount > 0 && totalTargetsCount < 30) {
            // Endgame Dash: Ignore ghost blockades completely and lock onto remaining targets
            coinResult = findClosestTarget(state, pacmanNode, targetNodes);
        } else if (totalTargetsCount >= 30) {
            // Tactical Radar: Find a safe path that entirely avoids ghost-occupied nodes
            coinResult = findSafestTarget(state, pacmanNode, targetNodes, activeGhosts);
            
            // Fallback Radar: If all safe paths are blocked, get the general direction via pure physical pathfinding
            if (coinResult == null || coinResult.direction() == null) {
                coinResult = findClosestTarget(state, pacmanNode, targetNodes); 
            }
        }
        
        Direction coinDir = coinResult != null ? coinResult.direction() : null;

        int currentCoins = state.getCoins().size();
        int currentBigCoins = state.getBigCoins().size();

        // Return the final abstract state for the Q-Table.
        // Ensure that the QState record ignores the last 4 parameters in its equals() and hashCode() methods!
        return new QState(ghostDir, ghostClose, brainPowered, coinDir, isFleeing, isCornered, 
                          currentCoins, currentBigCoins, activeGhostsCount, ghostDist);
    }

    /**
     * Finds the closest target while strictly avoiding nodes occupied by active ghosts.
     */
    private BFSResult findSafestTarget(GameState state, int startNode, Set<Integer> targets, Set<Integer> ghostNodes) {
        Queue<BFSNode> queue = new ArrayDeque<>();
        Set<Integer> visited = new HashSet<>();

        // Treat ghost exact locations as strict walls
        Set<Integer> dangerZones = new HashSet<>(ghostNodes);

        queue.add(new BFSNode(startNode, 0, null));
        visited.add(startNode);

        while (!queue.isEmpty()) {
            BFSNode current = queue.poll();

            if (targets.contains(current.id()) && current.id() != startNode) {
                return new BFSResult(current.distance(), current.firstStep());
            }

            for (Direction dir : Direction.values()) {
                Integer neighbor = state.getMazeMap().getNeighborInDirection(current.id(), dir);
                
                if (neighbor != null && !visited.contains(neighbor) && !dangerZones.contains(neighbor)) {
                    visited.add(neighbor);
                    Direction initDir = (current.firstStep() == null) ? dir : current.firstStep();
                    queue.add(new BFSNode(neighbor, current.distance() + 1, initDir));
                }
            }
        }
        
        return null; 
    }

    /**
     * A generic BFS algorithm to find the closest node from a set of targets (Ignores Ghosts).
     * Used for Endgame Overdrive and Fallback Radar.
     */
    private BFSResult findClosestTarget(GameState state, int startNode, Set<Integer> targetNodes) {
        if (targetNodes == null || targetNodes.isEmpty()) return null;
        if (targetNodes.contains(startNode)) return new BFSResult(0, null);

        MazeMap map = state.getMazeMap();
        Queue<BFSNode> queue = new ArrayDeque<>();
        Set<Integer> visited = new HashSet<>();

        visited.add(startNode);

        for (Direction dir : Direction.values()) {
            Integer neighbor = map.getNeighborInDirection(startNode, dir);
            if (neighbor != null) {
                visited.add(neighbor);
                queue.add(new BFSNode(neighbor, 1, dir));
            }
        }

        while (!queue.isEmpty()) {
            BFSNode current = queue.poll();

            if (targetNodes.contains(current.id())) {
                return new BFSResult(current.distance(), current.firstStep());
            }

            for (Direction dir : Direction.values()) {
                Integer neighbor = map.getNeighborInDirection(current.id(), dir);
                if (neighbor != null && !visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(new BFSNode(neighbor, current.distance() + 1, current.firstStep()));
                }
            }
        }
        return null;
    }

    /**
     * Advanced topology radar to detect if Pacman is caught in a pincer movement.
     */
    public boolean isPacmanCornered(GameState state, int pacmanNode, Set<Integer> activeGhosts) {
        int safeExits = 0;
        int maxRadarDepth = 6; // Look ahead 6 steps

        for (Direction dir : Direction.values()) {
            Integer neighbor = state.getMazeMap().getNeighborInDirection(pacmanNode, dir);
            
            if (neighbor != null) {
                // Cast a ray down this path to check for ghost blockades
                boolean pathBlocked = isGhostInPath(state, neighbor, activeGhosts, maxRadarDepth, pacmanNode);
                
                if (!pathBlocked) {
                    safeExits++;
                }
            }
        }
        // Cornered if 1 or 0 safe escape routes remain
        return safeExits <= 1;
    }

    /**
     * Helper ray-casting BFS to determine if a specific path branch leads to a ghost within maxDepth.
     */
    private boolean isGhostInPath(GameState state, int startNode, Set<Integer> ghostNodes, int maxDepth, int ignoreNode) {
        if (ghostNodes.contains(startNode)) return true;
        if (maxDepth <= 0) return false;

        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();
        
        queue.add(startNode);
        visited.add(startNode);
        // Prevent the radar from searching backwards
        visited.add(ignoreNode);
        
        int currentDepth = 0;
        while (!queue.isEmpty() && currentDepth < maxDepth) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                int curr = queue.poll();
                
                if (ghostNodes.contains(curr)) return true;
                
                for (Direction dir : Direction.values()) {
                    Integer neighbor = state.getMazeMap().getNeighborInDirection(curr, dir);
                    if (neighbor != null && !visited.contains(neighbor)) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
            currentDepth++;
        }
        return false;
    }

    // Data records to hold multi-value returns during analysis
    private record BFSResult(int distance, Direction direction) {}
    private record BFSNode(int id, int distance, Direction firstStep) {}
}