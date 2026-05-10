package com.pacman.engine.ai.pacman.qlearning;

import com.pacman.engine.model.Direction;

import java.io.Serializable;
import java.util.Objects;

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
    int activeGhostsCount,
    int ghostDistance
) implements Serializable {
    private static final long serialVersionUID = 6L;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QState qState = (QState) o;
        
        return isGhostClose == qState.isGhostClose &&
               isPowered == qState.isPowered &&
               isFleeing == qState.isFleeing &&
               isCornered == qState.isCornered &&
               closestGhostDirection == qState.closestGhostDirection &&
               closestCoinDirection == qState.closestCoinDirection;
    }

    @Override
    public int hashCode() {
        return Objects.hash(closestGhostDirection, isGhostClose, isPowered, closestCoinDirection, isFleeing, isCornered);
    }
}