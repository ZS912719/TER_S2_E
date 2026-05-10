package com.pacman.engine.ai.ghosts;

import com.pacman.engine.GameState;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.ai.core.GhostAIType;
import com.pacman.engine.ai.swarm.SwarmRole;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class SwarmAI implements GhostAI {

    private static final int FRESH_MEMORY_TICKS = 25;
    private static final int LOCAL_SEARCH_TICKS = 55;

    @Override
    public Direction getNextDirection(Ghost ghost, GameState state) {
        MazeMap maze = state.getMazeMap();

        List<Direction> possibleDirections = getPossibleDirections(ghost, maze);
        if (possibleDirections.isEmpty()) {
            return ghost.getDirection();
        }

        Integer knownPacmanNode = ghost.getLastKnownPacmanNode();
        int memoryAge = ghost.getTicksSincePacmanSeen();

        if (knownPacmanNode != null && memoryAge <= FRESH_MEMORY_TICKS) {
            SwarmRole role = determineRole(ghost, state);
            int targetNode = chooseTargetNode(role, ghost, state, knownPacmanNode);

            return chooseBestCombatDirection(
                    ghost,
                    state,
                    possibleDirections,
                    role,
                    targetNode,
                    knownPacmanNode
            );
        }

        if (knownPacmanNode != null && memoryAge <= LOCAL_SEARCH_TICKS) {
            return chooseSearchAroundLastKnownPacmanDirection(
                    ghost,
                    state,
                    possibleDirections,
                    knownPacmanNode
            );
        }

        Optional<Integer> distributedTarget = chooseDistributedExplorationTarget(ghost, state);

        if (distributedTarget.isPresent()) {
            return chooseSearchAroundBeliefDirection(
                    ghost,
                    state,
                    possibleDirections,
                    distributedTarget.get()
            );
        }

        return chooseSearchDirection(ghost, state, possibleDirections);
    }

    private Optional<Integer> chooseDistributedExplorationTarget(Ghost ghost, GameState state) {
        MazeMap maze = state.getMazeMap();
        List<Integer> candidates = new ArrayList<>();

        candidates.addAll(ghost.getBeliefMap().getTopCandidates(12));
        candidates.addAll(findFrontierNodes(ghost, maze));

        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        List<Ghost> swarms = getSwarms(state);
        int index = Math.max(0, swarms.indexOf(ghost));

        List<Integer> uniqueCandidates = candidates.stream()
                .distinct()
                .sorted(Comparator.comparingInt(n -> maze.manhattanDistance(ghost.getNodeId(), n)))
                .toList();

        return Optional.of(uniqueCandidates.get(index % uniqueCandidates.size()));
    }

    private List<Integer> findFrontierNodes(Ghost ghost, MazeMap maze) {
        List<Integer> frontiers = new ArrayList<>();

        for (Integer knownNode : ghost.getInternalMap().getKnownNodes()) {
            for (Integer neighbor : maze.getNeighbors(knownNode)) {
                if (!ghost.getInternalMap().isKnown(neighbor)) {
                    frontiers.add(knownNode);
                    break;
                }
            }
        }

        return frontiers;
    }

    private Direction chooseSearchAroundBeliefDirection(
            Ghost ghost,
            GameState state,
            List<Direction> possibleDirections,
            int beliefTarget
    ) {
        MazeMap maze = state.getMazeMap();
        Map<Direction, Double> scores = new EnumMap<>(Direction.class);

        for (Direction direction : possibleDirections) {
            Integer nextNode = maze.getNeighborInDirection(ghost.getNodeId(), direction);
            if (nextNode == null) continue;

            double score = 0.0;

            score += scoreTowardTarget(
                    maze,
                    ghost.getNodeId(),
                    nextNode,
                    beliefTarget
            ) * 5.5;

            if (!ghost.getInternalMap().isKnown(nextNode)) {
                score += 6.0;
            }

            for (int neighbor : maze.getNeighbors(nextNode)) {
                if (!ghost.getInternalMap().isKnown(neighbor)) {
                    score += 1.2;
                }
            }

            if (maze.getNeighbors(nextNode).size() >= 3) {
                score += 1.2;
            }

            score += scoreSpacingFromOtherSwarms(ghost, state, nextNode) * 1.0;
            score += antiOscillationScore(ghost, nextNode, direction);
            score += deterministicNoise(ghost, direction) * 0.25;

            scores.put(direction, score);
        }

        return bestDirection(scores, ghost);
    }

    private Direction chooseSearchAroundLastKnownPacmanDirection(
            Ghost ghost,
            GameState state,
            List<Direction> possibleDirections,
            int lastKnownPacmanNode
    ) {
        MazeMap maze = state.getMazeMap();
        Map<Direction, Double> scores = new EnumMap<>(Direction.class);

        for (Direction direction : possibleDirections) {
            Integer nextNode = maze.getNeighborInDirection(ghost.getNodeId(), direction);
            if (nextNode == null) continue;

            double score = 0.0;

            score += scoreTowardTarget(
                    maze,
                    ghost.getNodeId(),
                    nextNode,
                    lastKnownPacmanNode
            ) * 2.0;

            int distanceToLastKnown = maze.manhattanDistance(nextNode, lastKnownPacmanNode);
            if (distanceToLastKnown >= 2 && distanceToLastKnown <= 6) {
                score += 2.0;
            }

            if (!ghost.getInternalMap().isKnown(nextNode)) {
                score += 8.0;
            }

            for (int neighbor : maze.getNeighbors(nextNode)) {
                if (!ghost.getInternalMap().isKnown(neighbor)) {
                    score += 1.5;
                }
            }

            if (maze.getNeighbors(nextNode).size() >= 3) {
                score += 1.8;
            }

            score += antiOscillationScore(ghost, nextNode, direction);
            score += deterministicNoise(ghost, direction) * 0.3;

            scores.put(direction, score);
        }

        return bestDirection(scores, ghost);
    }

    private Direction chooseSearchDirection(
            Ghost ghost,
            GameState state,
            List<Direction> possibleDirections
    ) {
        MazeMap maze = state.getMazeMap();
        Map<Direction, Double> scores = new EnumMap<>(Direction.class);

        Integer nearestUnknown = findNearestUnknownNode(ghost, maze);

        for (Direction direction : possibleDirections) {
            Integer nextNode = maze.getNeighborInDirection(ghost.getNodeId(), direction);
            if (nextNode == null) continue;

            double score = 0.0;

            if (!ghost.getInternalMap().isKnown(nextNode)) {
                score += 9.0;
            }

            for (int neighbor : maze.getNeighbors(nextNode)) {
                if (!ghost.getInternalMap().isKnown(neighbor)) {
                    score += 1.6;
                }
            }

            if (nearestUnknown != null) {
                score += scoreTowardTarget(
                        maze,
                        ghost.getNodeId(),
                        nextNode,
                        nearestUnknown
                ) * 4.5;
            }

            score += maze.getNeighbors(nextNode).size() * 0.4;
            score += scoreSpacingFromOtherSwarms(ghost, state, nextNode) * 0.8;
            score += antiOscillationScore(ghost, nextNode, direction);
            score += deterministicNoise(ghost, direction) * 0.25;

            scores.put(direction, score);
        }

        return bestDirection(scores, ghost);
    }

    private Direction chooseBestCombatDirection(
            Ghost ghost,
            GameState state,
            List<Direction> possibleDirections,
            SwarmRole role,
            int targetNode,
            int knownPacmanNode
    ) {
        MazeMap maze = state.getMazeMap();
        Map<Direction, Double> scores = new EnumMap<>(Direction.class);

        for (Direction direction : possibleDirections) {
            Integer nextNode = maze.getNeighborInDirection(ghost.getNodeId(), direction);
            if (nextNode == null) continue;

            double score = 0.0;

            score += scoreTowardTarget(
                    maze,
                    ghost.getNodeId(),
                    nextNode,
                    targetNode
            ) * roleTargetWeight(role);

            score += scoreTowardTarget(
                    maze,
                    ghost.getNodeId(),
                    nextNode,
                    knownPacmanNode
            ) * rolePacmanPressureWeight(role);

            score += scoreSpacingFromOtherSwarms(ghost, state, nextNode) * 1.2;
            score += scoreTrapFormation(role, ghost, state, nextNode, knownPacmanNode) * 1.5;
            score += antiOscillationScore(ghost, nextNode, direction);

            if (direction == ghost.getDirection()) {
                score += 0.6;
            }

            score += deterministicNoise(ghost, direction) * 0.15;

            scores.put(direction, score);
        }

        return bestDirection(scores, ghost);
    }

    private double roleTargetWeight(SwarmRole role) {
        return switch (role) {
            case CHASE -> 6.0;
            case AMBUSH -> 5.0;
            case BLOCK -> 4.5;
            case CUT -> 4.8;
        };
    }

    private double rolePacmanPressureWeight(SwarmRole role) {
        return switch (role) {
            case CHASE -> 3.0;
            case AMBUSH -> 1.8;
            case BLOCK -> 1.5;
            case CUT -> 2.0;
        };
    }

    private double antiOscillationScore(Ghost ghost, int nextNode, Direction direction) {
        double score = 0.0;

        if (nextNode == ghost.getPreviousNodeId()) {
            score -= 10.0;
        }

        if (ghost.wasRecentlyVisited(nextNode)) {
            score -= 6.0;
        }

        if (direction == ghost.getDirection()) {
            score += 0.8;
        }

        return score;
    }

    private SwarmRole determineRole(Ghost ghost, GameState state) {
        List<Ghost> swarms = getSwarms(state);
        int index = swarms.indexOf(ghost);

        return switch (Math.floorMod(index, 4)) {
            case 0 -> SwarmRole.CHASE;
            case 1 -> SwarmRole.AMBUSH;
            case 2 -> SwarmRole.BLOCK;
            default -> SwarmRole.CUT;
        };
    }

    private List<Ghost> getSwarms(GameState state) {
        return state.getGhosts().stream()
                .filter(g -> g.getAiType() == GhostAIType.SWARM)
                .toList();
    }

    private int chooseTargetNode(
            SwarmRole role,
            Ghost ghost,
            GameState state,
            int knownPacmanNode
    ) {
        MazeMap maze = state.getMazeMap();
        Direction pacmanDirection = inferPacmanDirectionFromMemory(state, knownPacmanNode);

        return switch (role) {
            case CHASE -> knownPacmanNode;
            case AMBUSH -> getNodeAhead(maze, knownPacmanNode, pacmanDirection, 4);
            case BLOCK -> chooseBlockingNode(maze, knownPacmanNode, pacmanDirection);
            case CUT -> chooseCutoffNode(maze, knownPacmanNode);
        };
    }

    private Direction inferPacmanDirectionFromMemory(GameState state, int pacmanNode) {
        MazeMap maze = state.getMazeMap();
        int previous = state.getPacman().getPreviousNodeId();

        for (Direction direction : Direction.values()) {
            Integer next = maze.getNeighborInDirection(previous, direction);
            if (next != null && next == pacmanNode) {
                return direction;
            }
        }

        return Direction.LEFT;
    }

    private int getNodeAhead(MazeMap maze, int start, Direction direction, int steps) {
        int current = start;

        for (int i = 0; i < steps; i++) {
            Integer next = maze.getNeighborInDirection(current, direction);
            if (next == null) {
                break;
            }
            current = next;
        }

        return current;
    }

    private int chooseBlockingNode(MazeMap maze, int pacmanNode, Direction pacmanDirection) {
        int ahead = getNodeAhead(maze, pacmanNode, pacmanDirection, 6);
        return maze.getNeighbors(ahead).isEmpty() ? pacmanNode : ahead;
    }

    private int chooseCutoffNode(MazeMap maze, int pacmanNode) {
        List<Integer> neighbors = maze.getNeighbors(pacmanNode);

        if (neighbors.isEmpty()) {
            return pacmanNode;
        }

        return neighbors.stream()
                .max(Comparator.comparingInt(n -> maze.getNeighbors(n).size()))
                .orElse(pacmanNode);
    }

    private Integer findNearestUnknownNode(Ghost ghost, MazeMap maze) {
        Queue<Integer> queue = new ArrayDeque<>();
        Set<Integer> visited = new HashSet<>();

        int start = ghost.getNodeId();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            if (!ghost.getInternalMap().isKnown(current)) {
                return current;
            }

            for (int neighbor : maze.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        return null;
    }

    private double scoreTowardTarget(
            MazeMap maze,
            int currentNode,
            int candidateNode,
            int targetNode
    ) {
        int currentDistance = maze.manhattanDistance(currentNode, targetNode);
        int candidateDistance = maze.manhattanDistance(candidateNode, targetNode);

        return currentDistance - candidateDistance;
    }

    private double scoreSpacingFromOtherSwarms(Ghost ghost, GameState state, int candidateNode) {
        MazeMap maze = state.getMazeMap();
        double score = 0.0;

        for (Ghost other : state.getGhosts()) {
            if (other == ghost) continue;
            if (other.getAiType() != GhostAIType.SWARM) continue;

            int distance = maze.manhattanDistance(candidateNode, other.getNodeId());

            if (distance == 0) score -= 10.0;
            else if (distance == 1) score -= 3.0;
            else if (distance == 2) score -= 1.0;
            else if (distance >= 4 && distance <= 8) score += 0.3;
        }

        return score;
    }

    private double scoreTrapFormation(
            SwarmRole role,
            Ghost ghost,
            GameState state,
            int candidateNode,
            int knownPacmanNode
    ) {
        MazeMap maze = state.getMazeMap();

        int distanceToPacman = maze.manhattanDistance(candidateNode, knownPacmanNode);
        int degree = maze.getNeighbors(candidateNode).size();

        return switch (role) {
            case CHASE -> -distanceToPacman * 0.2;
            case AMBUSH -> degree >= 3 ? 1.0 : 0.0;
            case BLOCK -> degree <= 2 ? 1.5 : 0.3;
            case CUT -> degree >= 3 ? 1.3 : 0.0;
        };
    }

    private Direction bestDirection(Map<Direction, Double> scores, Ghost ghost) {
        if (scores.isEmpty()) {
            return ghost.getDirection();
        }

        return scores.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(ghost.getDirection());
    }

    private List<Direction> getPossibleDirections(Ghost ghost, MazeMap maze) {
        List<Direction> directions = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            Integer next = maze.getNeighborInDirection(ghost.getNodeId(), direction);
            if (next != null) {
                directions.add(direction);
            }
        }

        return directions;
    }

    private double deterministicNoise(Ghost ghost, Direction direction) {
        int hash = Objects.hash(System.identityHashCode(ghost), direction);
        return ((hash % 1000) / 1000.0) - 0.5;
    }
}