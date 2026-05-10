package com.pacman.engine.ai.pacman.qlearning;

import com.pacman.engine.model.Direction;

import java.io.Serializable;

/**
 * Discretized low-dimensional Q-Learning state.
 */
public record QState(
    Direction closestGhostDirection,
    boolean isGhostClose,
    boolean isPowered,
    Direction closestCoinDirection,
    boolean isFleeing,
    boolean isCornered,
    int remainingCoins,
    int remainingBigCoins,
    int activeGhostsCount
) implements Serializable {
    private static final long serialVersionUID = 4L;
}