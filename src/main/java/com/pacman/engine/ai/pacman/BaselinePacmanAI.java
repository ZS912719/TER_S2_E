package com.pacman.engine.ai.pacman;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class BaselinePacmanAI implements PacmanAI {

    private final Random random;

    public BaselinePacmanAI() {
        this.random = new Random();
    }

    public BaselinePacmanAI(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public Direction getNextDirection(Pacman pacman, GameState state) {
        int pacmanNode = pacman.getNodeId();
        MazeMap map = state.getMazeMap();

        // Check for ghost
        Direction ghostInteractionDirection = findGhostInteractionDirection(pacmanNode, map, state.getGhosts(), state.areGhostsEdible());
        if (ghostInteractionDirection != null) {
            return ghostInteractionDirection;
        }

        // Check for coins
        Direction coinDirection = findCoinDirection(pacmanNode, map, state.getCoins(), state.getBigCoins());
        if (coinDirection != null) {
            return coinDirection;
        }

        // Explore unvisited paths
        return findExplorationDirection(pacman, map, state.getVisitedNodesByPacman());
    }

    private Direction findGhostInteractionDirection(int pacmanNode, MazeMap map, List<Ghost> ghosts, boolean ghostsEdible) {
        Map<Direction, Integer> visibleGhosts = new HashMap<>();
        Map<Integer, Ghost> ghostLocations = new HashMap<>();
             for (Ghost ghost : ghosts) {
            ghostLocations.put(ghost.getNodeId(), ghost);
               }

             for (Direction dir:Direction.values()){
                 Integer currentNode = pacmanNode;
                             while (true) {
                                currentNode = map.getNeighborInDirection(currentNode, dir);
                             if (currentNode == null) {
                                    break;
                                 }
                                if (ghostLocations.containsKey(currentNode)) {
                                    visibleGhosts.put(dir, currentNode);
                                     break;
                     }
                 }
             }

        if (visibleGhosts.isEmpty()) {
            return null;
        }
        if (ghostsEdible) {
            Direction chaseDirection = null;
            int minDistance = Integer.MAX_VALUE;

            for (Map.Entry<Direction, Integer> entry : visibleGhosts.entrySet()) {
                int dist = manhattanDistance(pacmanNode, entry.getValue(), map);
                if (dist < minDistance) {
                    minDistance = dist;
                    chaseDirection = entry.getKey();
                }
            }
            return chaseDirection;
        }

        Direction bestEscapeDir = null;
        int maxMinDistance = -1;

        List<Direction> possibleMoves = getValidMoves(pacmanNode, map, null);

        for (Direction moveDir : possibleMoves) {
            Integer nextNode = map.getNeighborInDirection(pacmanNode, moveDir);
            if (nextNode == null) continue;

            int minGhostDistFromNextNode = Integer.MAX_VALUE;
            for (Integer ghostNode : visibleGhosts.values()) {
                minGhostDistFromNextNode = Math.min(minGhostDistFromNextNode, manhattanDistance(nextNode, ghostNode, map));
            }

            if (minGhostDistFromNextNode > maxMinDistance) {
                maxMinDistance = minGhostDistFromNextNode;
                bestEscapeDir = moveDir;
            }
        }
        return bestEscapeDir;
    }

    private Direction findCoinDirection(int pacmanNode, MazeMap map, Set<Integer> coins, Set<Integer> bigCoins) {
        for (Direction dir : Direction.values()) {
            Integer nextNode = map.getNeighborInDirection(pacmanNode, dir);
            if (nextNode != null && bigCoins.contains(nextNode)) {
                return dir;
            }
        }

        for (Direction dir : Direction.values()) {
            Integer nextNode = map.getNeighborInDirection(pacmanNode, dir);
            if (nextNode != null && coins.contains(nextNode)) {
                return dir;
            }
        }
        return null;
    }

    private Direction findExplorationDirection(Pacman pacman, MazeMap map, Set<Integer> visitedNodes) {
        int pacmanNode = pacman.getNodeId();
        Direction currentDirection = pacman.getDirection();

        List<Direction> validMoves = getValidMoves(pacmanNode, map, currentDirection);

        List<Direction> unvisitedDirections = new ArrayList<>();
        for (Direction dir : validMoves) {
            Integer nextNode = map.getNeighborInDirection(pacmanNode, dir);
            if (nextNode != null && !visitedNodes.contains(nextNode)) {
                unvisitedDirections.add(dir);
            }
        }

        if (!unvisitedDirections.isEmpty()) {
            if (unvisitedDirections.contains(currentDirection)) {
                return currentDirection;
            }
            return unvisitedDirections.get(random.nextInt(unvisitedDirections.size()));
        }

        if (validMoves.contains(currentDirection)) {
            return currentDirection;
        }

        if (!validMoves.isEmpty()) {
            return validMoves.get(random.nextInt(validMoves.size()));
        }

        return Direction.UP;
    }

    private List<Direction> getValidMoves(int node, MazeMap map, Direction currentDirection) {
        List<Direction> possibleDirections = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            if (map.getNeighborInDirection(node, dir) != null) {
                possibleDirections.add(dir);
            }
        }

        if (currentDirection != null && possibleDirections.size() > 1) {
            possibleDirections.remove(currentDirection.getOpposite());
        }
        return possibleDirections;
    }



    private int manhattanDistance(int a, int b, MazeMap map) {
        int ar = map.getRow(a);
        int ac = map.getCol(a);
        int br = map.getRow(b);
        int bc = map.getCol(b);
        return Math.abs(ar - br) + Math.abs(ac - bc);
    }
}