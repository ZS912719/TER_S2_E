package com.pacman.engine.ai.ghosts;


import com.pacman.engine.GameState;
import com.pacman.engine.ai.core.GhostAI;
import com.pacman.engine.ai.movement.GhostMovementHelper;
import com.pacman.engine.ai.social.SocialSignal;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

import java.util.*;

public class SocialGhostAI implements GhostAI {

    private final Random random = new Random();

    // Dernière position connue de Pac-Man
    private Integer lastKnownPacmanNode = null;

    // Cible de patrouille quand plusieurs socials couvrent le terrain
    private Integer patrolTarget = null;

    @Override
    public Direction getNextDirection(Ghost ghost, GameState state) {

        // 1) Sortie de la ghost house
        if (ghost.isInsideGhostHouse() && ghost.hasForcedExitStep()) {
            Integer nextNode = ghost.nextForcedExitNode();
            if (nextNode == null) {
                return ghost.getDirection();
            }

            return GhostMovementHelper.calculateDirection(
                    ghost.getNodeId(),
                    nextNode,
                    state.getMazeMap(),
                    ghost.getDirection()
            );
        }

        MazeMap map = state.getMazeMap();
        int ghostNode = ghost.getNodeId();
        int pacmanNode = state.getPacman().getNodeId();

        // 2) Pac-Man visible directement -> priorité max
        if (isVisibleInCorridor(ghostNode, pacmanNode, map)) {
            patrolTarget = null;
            lastKnownPacmanNode = pacmanNode;

            state.getSocialBoard().emit(
                    new SocialSignal(
                            ghost.getName(),
                            pacmanNode,
                            ghostNode,
                            3.0f
                    )
            );

            Integer nextStep = findNextStepBFS(ghostNode, pacmanNode, map);
            if (nextStep != null) {
                return GhostMovementHelper.calculateDirection(
                        ghostNode,
                        nextStep,
                        map,
                        ghost.getDirection()
                );
            }
        }

        boolean hasOtherSocials = hasOtherSocialGhosts(ghost, state);

        // 3) Plusieurs socials : coopération + couverture de zone
        if (hasOtherSocials) {
            SocialSignal bestSignal = chooseBestSignalFor(ghost, state);

            if (bestSignal != null) {
                patrolTarget = null;
                lastKnownPacmanNode = bestSignal.getPacmanNodeId();

                Integer nextStep = findNextStepBFS(ghostNode, bestSignal.getPacmanNodeId(), map);
                if (nextStep != null) {
                    return GhostMovementHelper.calculateDirection(
                            ghostNode,
                            nextStep,
                            map,
                            ghost.getDirection()
                    );
                }
            }

            if (lastKnownPacmanNode != null) {
                if (ghostNode == lastKnownPacmanNode) {
                    lastKnownPacmanNode = null;
                } else {
                    Integer nextStep = findNextStepBFS(ghostNode, lastKnownPacmanNode, map);
                    if (nextStep != null) {
                        patrolTarget = null;
                        return GhostMovementHelper.calculateDirection(
                                ghostNode,
                                nextStep,
                                map,
                                ghost.getDirection()
                        );
                    } else {
                        lastKnownPacmanNode = null;
                    }
                }
            }

            return getZoneSearchDirection(ghost, state);
        }

        // 4) Seul social : support d’un ghost non-social
        Ghost leader = findSupportTargetGhost(ghost, state);
        if (leader != null) {
            Integer supportTarget = chooseWideOrbitPosition(ghost, leader, state);

            if (supportTarget != null && supportTarget != ghostNode) {
                Integer nextStep = findNextStepBFS(ghostNode, supportTarget, map);
                if (nextStep != null) {
                    patrolTarget = null;
                    return GhostMovementHelper.calculateDirection(
                            ghostNode,
                            nextStep,
                            map,
                            ghost.getDirection()
                    );
                }
            }
        }

        // 5) Dernière position connue, même seul
        if (lastKnownPacmanNode != null) {
            if (ghostNode == lastKnownPacmanNode) {
                lastKnownPacmanNode = null;
            } else {
                Integer nextStep = findNextStepBFS(ghostNode, lastKnownPacmanNode, map);
                if (nextStep != null) {
                    patrolTarget = null;
                    return GhostMovementHelper.calculateDirection(
                            ghostNode,
                            nextStep,
                            map,
                            ghost.getDirection()
                    );
                } else {
                    lastKnownPacmanNode = null;
                }
            }
        }

        // 6) Fallback final
        patrolTarget = null;
        return GhostMovementHelper.getSmoothedRandomDirection(ghost, state, random);
    }

    private Direction getZoneSearchDirection(Ghost ghost, GameState state) {
        MazeMap map = state.getMazeMap();
        int ghostNode = ghost.getNodeId();

        if (patrolTarget == null
                || ghostNode == patrolTarget
                || !map.isValidNode(patrolTarget)
                || !isInAssignedZone(ghost, state, patrolTarget)) {
            patrolTarget = choosePatrolTargetInZone(ghost, state);
        }

        if (patrolTarget != null) {
            Integer nextStep = findNextStepBFS(ghostNode, patrolTarget, map);

            if (nextStep != null) {
                return GhostMovementHelper.calculateDirection(
                        ghostNode,
                        nextStep,
                        map,
                        ghost.getDirection()
                );
            }

            patrolTarget = null;
        }

        return GhostMovementHelper.getSmoothedRandomDirection(ghost, state, random);
    }

    private Integer choosePatrolTargetInZone(Ghost ghost, GameState state) {
        MazeMap map = state.getMazeMap();
        List<Integer> candidates = new ArrayList<>();

        for (int nodeId = 0; nodeId < map.getWidth() * map.getHeight(); nodeId++) {
            if (!map.isValidNode(nodeId)) continue;
            if (!isInAssignedZone(ghost, state, nodeId)) continue;
            candidates.add(nodeId);
        }

        if (candidates.isEmpty()) {
            return null;
        }

        int current = ghost.getNodeId();
        List<Integer> farCandidates = new ArrayList<>();

        for (Integer node : candidates) {
            if (manhattanDistance(current, node, map) >= 6) {
                farCandidates.add(node);
            }
        }

        if (!farCandidates.isEmpty()) {
            return farCandidates.get(random.nextInt(farCandidates.size()));
        }

        return candidates.get(random.nextInt(candidates.size()));
    }

    private boolean hasOtherSocialGhosts(Ghost self, GameState state) {
        for (Ghost ghost : state.getGhosts()) {
            if (ghost == self) continue;
            if (ghost.getAI() instanceof SocialGhostAI) {
                return true;
            }
        }
        return false;
    }

    private List<Ghost> getSocialGhosts(GameState state) {
        List<Ghost> socials = new ArrayList<>();
        for (Ghost ghost : state.getGhosts()) {
            if (ghost.getAI() instanceof SocialGhostAI) {
                socials.add(ghost);
            }
        }
        return socials;
    }

    private boolean isInAssignedZone(Ghost ghost, GameState state, int nodeId) {
        MazeMap map = state.getMazeMap();
        int col = map.getCol(nodeId);

        List<Ghost> socials = getSocialGhosts(state);
        int index = socials.indexOf(ghost);

        if (socials.isEmpty() || index < 0) {
            return true;
        }

        if (socials.size() == 1) {
            return true;
        }

        int bandWidth = Math.max(1, map.getWidth() / socials.size());
        int minCol = index * bandWidth;
        int maxCol = (index == socials.size() - 1) ? map.getWidth() : (index + 1) * bandWidth;

        return col >= minCol && col < maxCol;
    }

    private SocialSignal chooseBestSignalFor(Ghost ghost, GameState state) {
        List<SocialSignal> signals = state.getSocialBoard().getSignals();
        if (signals.isEmpty()) {
            return null;
        }

        SocialSignal best = null;
        int bestDistance = Integer.MAX_VALUE;

        for (SocialSignal signal : signals) {
            if (signal.getEmitterName().equals(ghost.getName())) {
                continue;
            }

            int dist = manhattanDistance(
                    ghost.getNodeId(),
                    signal.getPacmanNodeId(),
                    state.getMazeMap()
            );

            if (dist < bestDistance) {
                bestDistance = dist;
                best = signal;
            }
        }

        return best;
    }

    private Ghost findSupportTargetGhost(Ghost self, GameState state) {
        Ghost best = null;
        int bestDist = Integer.MAX_VALUE;

        for (Ghost ghost : state.getGhosts()) {
            if (ghost == self) continue;
            if (ghost.getAI() instanceof SocialGhostAI) continue;

            int dist = manhattanDistance(
                    self.getNodeId(),
                    ghost.getNodeId(),
                    state.getMazeMap()
            );

            if (dist < bestDist) {
                bestDist = dist;
                best = ghost;
            }
        }

        return best;
    }

    private Integer chooseWideOrbitPosition(Ghost self, Ghost leader, GameState state) {
        MazeMap map = state.getMazeMap();
        int selfNode = self.getNodeId();
        int leaderNode = leader.getNodeId();

        // On explore un rayon BFS autour du leader
        final int MAX_RADIUS = 6;

        Queue<Integer> queue = new ArrayDeque<>();
        Map<Integer, Integer> distance = new HashMap<>();
        List<Integer> candidates = new ArrayList<>();

        queue.add(leaderNode);
        distance.put(leaderNode, 0);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            int dist = distance.get(current);

            if (dist > MAX_RADIUS) {
                continue;
            }

            // On ne prend pas la case du leader lui-même
            if (current != leaderNode) {
                candidates.add(current);
            }

            if (dist == MAX_RADIUS) {
                continue;
            }

            for (Integer neighbor : map.getNeighbors(current)) {
                if (!distance.containsKey(neighbor)) {
                    distance.put(neighbor, dist + 1);
                    queue.add(neighbor);
                }
            }
        }

        if (candidates.isEmpty()) {
            return leaderNode;
        }

        Integer best = null;
        int bestScore = Integer.MAX_VALUE;

        for (Integer candidate : candidates) {
            int distToLeader = distance.getOrDefault(candidate, MAX_RADIUS + 1);
            int distToSelf = manhattanDistance(candidate, selfNode, map);

            // On veut :
            // - rester dans une couronne autour du leader
            // - éviter les cases trop proches du leader
            // - éviter les cases déjà trop proches du social ghost
            int leaderPenalty = Math.abs(distToLeader - 4) * 4; // cible idéale ~4 cases du leader
            int selfPenalty = Math.abs(distToSelf - 5);          // cible idéale ~5 cases de soi
            int randomTieBreak = random.nextInt(3);

            int score = leaderPenalty + selfPenalty + randomTieBreak;

            if (best == null || score < bestScore) {
                best = candidate;
                bestScore = score;
            }
        }

        return best;
    }

    private boolean isVisibleInCorridor(int from, int to, MazeMap map) {
        int fromRow = map.getRow(from);
        int fromCol = map.getCol(from);
        int toRow = map.getRow(to);
        int toCol = map.getCol(to);

        if (fromRow == toRow) {
            Direction dir = chooseHorizontalDirection(fromCol, toCol, map.getWidth());
            Integer current = from;

            while (current != null && current != to) {
                current = map.getNeighborInDirection(current, dir);
            }

            return current != null && current == to;
        }

        if (fromCol == toCol) {
            Direction dir = (toRow > fromRow) ? Direction.DOWN : Direction.UP;
            Integer current = from;

            while (current != null && current != to) {
                current = map.getNeighborInDirection(current, dir);
            }

            return current != null && current == to;
        }

        return false;
    }

    private Direction chooseHorizontalDirection(int fromCol, int toCol, int width) {
        int rightDist = (toCol - fromCol + width) % width;
        int leftDist = (fromCol - toCol + width) % width;
        return (rightDist < leftDist) ? Direction.RIGHT : Direction.LEFT;
    }

    private Integer findNextStepBFS(int start, int target, MazeMap map) {
        Queue<Integer> queue = new ArrayDeque<>();
        Map<Integer, Integer> parent = new HashMap<>();
        Set<Integer> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            if (current == target) {
                break;
            }

            for (Integer neighbor : map.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        if (!visited.contains(target)) {
            return null;
        }

        int current = target;
        while (parent.containsKey(current) && parent.get(current) != start) {
            current = parent.get(current);
        }

        return current;
    }

    private int manhattanDistance(int a, int b, MazeMap map) {
        int ar = map.getRow(a);
        int ac = map.getCol(a);
        int br = map.getRow(b);
        int bc = map.getCol(b);
        return Math.abs(ar - br) + Math.abs(ac - bc);
    }
}