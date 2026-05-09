package com.pacman.engine.ai.pacman.beliefs;

import com.pacman.engine.GameState;
import com.pacman.engine.ai.pacman.qlearning.QState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Belief layer in BDI architecture.
 * Translates complex continuous game state into AI-evaluable abstractions.
 */
public class BeliefBase {

    /**
     * Extracts discrete features from the current game state.
     * Pure function, no side effects on GameState.
     *
     * @param state Macro game state
     * @return QState object for Q-Learning
     */
    public QState extractDiscreteState(GameState state, boolean isFleeing) {
        int pacmanNode = state.getPacman().getNodeId();

        // 1. Analyze Ghost threats (ignoring those still in the ghost house)
        Set<Integer> ghostNodes = state.getGhosts().stream()
                .filter(g -> !g.isInsideGhostHouse())
                .map(Ghost::getNodeId)
                .collect(Collectors.toSet());

        BFSResult ghostResult = findClosestTarget(state, pacmanNode, ghostNodes);
        Direction ghostDir = ghostResult != null ? ghostResult.direction() : null;
        boolean ghostClose = ghostResult != null && ghostResult.distance() <= 3;

        // 2. Assess Pacman's current power state
        boolean powered = state.getPacman().isPowered();
        
        // 3. Locate the nearest objective (regular coins + power pellets)
        Set<Integer> coinNodes = new HashSet<>(state.getCoins());
        coinNodes.addAll(state.getBigCoins());
        
        BFSResult coinResult = findClosestTarget(state, pacmanNode, coinNodes);
        Direction coinDir = coinResult != null ? coinResult.direction() : null;

        return new QState(ghostDir, ghostClose, powered, coinDir, isFleeing);
    }

    /**
     * A generic BFS algorithm to find the closest node from a set of targets.
     * Pure function, no side effects on GameState.
     */
    private BFSResult findClosestTarget(GameState state, int startNode, Set<Integer> targetNodes) {
        if (targetNodes == null || targetNodes.isEmpty()) return null;
        if (targetNodes.contains(startNode)) return new BFSResult(0, null);

        MazeMap map = state.getMazeMap();
        Queue<BFSNode> queue = new ArrayDeque<>();
        Set<Integer> visited = new HashSet<>();

        visited.add(startNode);

        // Enqueue the first valid steps from the starting position
        for (Direction dir : Direction.values()) {
            Integer neighbor = map.getNeighborInDirection(startNode, dir);
            if (neighbor != null) {
                visited.add(neighbor);
                queue.add(new BFSNode(neighbor, 1, dir));
            }
        }

        // Traverse layer by layer
        while (!queue.isEmpty()) {
            BFSNode current = queue.poll();

            // The first target node we hit is guaranteed to be the closest
            if (targetNodes.contains(current.id())) {
                return new BFSResult(current.distance(), current.firstStep());
            }

            for (Direction dir : Direction.values()) {
                Integer neighbor = map.getNeighborInDirection(current.id(), dir);
                if (neighbor != null && !visited.contains(neighbor)) {
                    visited.add(neighbor);
                    // Keep propagating the `firstStep` taken to get to this branch
                    queue.add(new BFSNode(neighbor, current.distance() + 1, current.firstStep()));
                }
            }
        }
        return null;
    }

    // Data records to hold multi-value returns during analysis
    private record BFSResult(int distance, Direction direction) {}
    private record BFSNode(int id, int distance, Direction firstStep) {}
    
}