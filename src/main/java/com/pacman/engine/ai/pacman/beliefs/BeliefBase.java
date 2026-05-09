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
        Set<Integer> activeGhosts = state.getGhosts().stream()
                .filter(g -> !g.isInsideGhostHouse())
                .map(Ghost::getNodeId)
                .collect(Collectors.toSet());

        BFSResult ghostResult = findClosestTarget(state, pacmanNode, activeGhosts);
        Direction ghostDir = ghostResult != null ? ghostResult.direction() : null;
        boolean ghostClose = ghostResult != null && ghostResult.distance() <= 3;

        boolean cornered = isPacmanCornered(state, pacmanNode, activeGhosts, 5);

        // 2. Assess Pacman's current power state
        boolean powered = state.getPacman().isPowered();
        
        // 3. Locate the nearest objective (regular coins + power pellets)
        Set<Integer> coinNodes = new HashSet<>(state.getCoins());
        coinNodes.addAll(state.getBigCoins());
        BFSResult coinResult = findClosestTarget(state, pacmanNode, coinNodes);
        Direction coinDir = coinResult != null ? coinResult.direction() : null;

        return new QState(ghostDir, ghostClose, powered, coinDir, isFleeing, cornered);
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
    private boolean isPacmanCornered(GameState state, int startNode, Set<Integer> ghostNodes, int dangerRadius) {
        if (ghostNodes.isEmpty()) return false;
        
        Set<Direction> dangerDirections = new HashSet<>();
        
        for (Direction initialDir : Direction.values()) {
            Integer neighbor = state.getMazeMap().getNeighborInDirection(startNode, initialDir);
            if (neighbor != null) {
                if (isGhostInPath(state, neighbor, ghostNodes, dangerRadius - 1, startNode)) {
                    dangerDirections.add(initialDir);
                }
            }
        }
        
        return dangerDirections.size() >= 2;
    }

    private boolean isGhostInPath(GameState state, int startNode, Set<Integer> ghostNodes, int maxDepth, int ignoreNode) {
        if (ghostNodes.contains(startNode)) return true;
        if (maxDepth <= 0) return false;

        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();
        
        queue.add(startNode);
        visited.add(startNode);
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