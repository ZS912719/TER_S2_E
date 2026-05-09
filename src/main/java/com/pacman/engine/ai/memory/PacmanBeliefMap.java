package com.pacman.engine.ai.memory;

import com.pacman.engine.model.MazeMap;

import java.util.*;

public class PacmanBeliefMap {

    private final Map<Integer, Double> probabilities = new HashMap<>();

    public void reset() {
        probabilities.clear();
    }

    public void setCertainPosition(int nodeId) {
        probabilities.clear();
        probabilities.put(nodeId, 1.0);
    }

    public void spread(MazeMap maze) {
        Map<Integer, Double> next = new HashMap<>();

        for (Map.Entry<Integer, Double> entry : probabilities.entrySet()) {
            int node = entry.getKey();
            double probability = entry.getValue();

            List<Integer> neighbors = maze.getNeighbors(node);

            if (neighbors.isEmpty()) {
                next.merge(node, probability, Double::sum);
                continue;
            }

            double share = probability / neighbors.size();

            for (int neighbor : neighbors) {
                next.merge(neighbor, share, Double::sum);
            }
        }

        probabilities.clear();
        probabilities.putAll(next);
        normalize();
    }

    public void removeVisibleNodes(Set<Integer> visibleNodes) {
        for (Integer node : visibleNodes) {
            probabilities.remove(node);
        }
        normalize();
    }

    public Optional<Integer> getMostLikelyNode() {
        return probabilities.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    public List<Integer> getTopCandidates(int limit) {
        return probabilities.entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();
    }

    public boolean isEmpty() {
        return probabilities.isEmpty();
    }

    private void normalize() {
        double sum = probabilities.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        if (sum <= 0.0) {
            return;
        }

        for (Integer node : new ArrayList<>(probabilities.keySet())) {
            probabilities.put(node, probabilities.get(node) / sum);
        }
    }
}