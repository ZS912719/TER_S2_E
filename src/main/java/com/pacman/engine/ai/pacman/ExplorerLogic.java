package com.pacman.engine.ai.pacman;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.*;


public class ExplorerLogic {

    private final Set<Integer> visitedNodes = new HashSet<>();
    private final Set<Integer> knownPellets = new HashSet<>();
    private final Set<Integer> knownPowerPellets = new HashSet<>();
      private final Map<Integer, Ghost> knownGhostLocations = new HashMap<>(); // NodeId -> Ghost


    public void updateMemory(int currentNode, MazeMap maze, GameState gameState) {
        visitedNodes.add(currentNode);
        knownPellets.removeIf(pelletNode ->
                !gameState.getCoins().contains(pelletNode) && !gameState.getBigCoins().contains(pelletNode));
        knownPowerPellets.removeIf(pelletNode -> !gameState.getBigCoins().contains(pelletNode));
        knownGhostLocations.entrySet().removeIf(entry -> !gameState.getGhosts().stream().anyMatch(g -> g.getNodeId() == entry.getKey()));

        for (int neighbor : maze.getNeighbors(currentNode)) {
            if (gameState.getCoins().contains(neighbor)) {
                knownPellets.add(neighbor);
            } else if (gameState.getBigCoins().contains(neighbor)) {
                knownPowerPellets.add(neighbor);
            }
            gameState.getGhosts().stream()
                                        .filter(g -> g.getNodeId() == neighbor)
                                       .forEach(g -> knownGhostLocations.put(g.getNodeId(), g));

        }
    }

    public Set<Integer> getKnownPellets() {
        return Collections.unmodifiableSet(knownPellets);
    }

    public Set<Integer> getVisitedNodes() {
        return Collections.unmodifiableSet(visitedNodes);
    }

    public int findNextStep(int startNode, MazeMap maze) {
        Queue<Integer> queue = new LinkedList<>();
        Map<Integer, Integer> cameFrom = new HashMap<>();

        queue.add(startNode);
        cameFrom.put(startNode, null);

        List<Integer> pathToClosestUnvisited = null;

        while (!queue.isEmpty()) {
            int current = queue.poll();

            // Priority 1: Is the current node a known pellet?
            if (knownPellets.contains(current)) {
                return reconstructFirstStep(startNode, current, cameFrom);
            }

            // Priority 2: If not, is this the first unexplored node we've found?
            if (pathToClosestUnvisited == null && !visitedNodes.contains(current)) {
                pathToClosestUnvisited = new ArrayList<>();
                Integer step = current;
                while(step != null) {
                    pathToClosestUnvisited.add(0, step);
                    step = cameFrom.get(step);
                }
            }

            for (int neighbor : maze.getNeighbors(current)) {
                if (!cameFrom.containsKey(neighbor)) {
                    cameFrom.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        // If we found a path to an unexplored node, take the first step.
        if (pathToClosestUnvisited != null && pathToClosestUnvisited.size() > 1) {
            return pathToClosestUnvisited.get(1);
        }

        return -1; // No known pellets and no unexplored nodes found.
    }

    private int reconstructFirstStep(int start, int end, Map<Integer, Integer> cameFrom) {
        int step = end;
        // Backtrack from the target until we find the node right after the start.
        while (cameFrom.get(step) != null && cameFrom.get(step) != start) {
            step = cameFrom.get(step);
        }
        return step;
    }

    public Set<Integer> getKnownPowerPellets() {
                return Collections.unmodifiableSet(knownPowerPellets);
            }

            public Map<Integer, Ghost> getKnownGhostLocations() {
                return Collections.unmodifiableMap(knownGhostLocations);
           }

    public List<Ghost> findVisibleThreats(int startNode, GameState gameState, MazeMap maze) {
        List<Ghost> visibleThreats = new ArrayList<>();
        for (Direction dir : Direction.values()) {
                      int currentNode = startNode;
                      while (true) {
                int width = maze.getWidth();
                               int potentialNextNode;
                              switch (dir) {
                    case UP:    potentialNextNode = currentNode - width; break;
                                      case DOWN:  potentialNextNode = currentNode + width; break;
                                      case LEFT:  potentialNextNode = (currentNode % width == 0) ? currentNode + width - 1 : currentNode - 1; break;
                                       case RIGHT: potentialNextNode = (currentNode % width == width - 1) ? currentNode - (width - 1) : currentNode + 1; break;
                                       default:    continue;
                        }
                // If the path is blocked by a wall, stop looking in this direction.
                if (!maze.getNeighbors(currentNode).contains(potentialNextNode)) {
                                     break;
                                   }
                        currentNode = potentialNextNode;
                // Check if a ghost is at this visible node
                        final int currentVisibleNode = currentNode; // Capture the current node value for the lambda
                        Optional<Ghost> ghostAtNode = gameState.getGhosts().stream()
                                                                          .filter(g -> g.getNodeId() == currentVisibleNode)
                                                                           .findFirst();
                if (ghostAtNode.isPresent()) {
                    Ghost ghost = ghostAtNode.get();
                    visibleThreats.add(ghost);
                                       knownGhostLocations.put(ghost.getNodeId(), ghost); // Add to memory
                    break; // Found a ghost, stop looking further down this path.
                }
                          }
                   }
               return visibleThreats;
            }
}