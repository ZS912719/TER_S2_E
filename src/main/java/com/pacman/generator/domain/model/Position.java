package com.pacman.generator.domain.model;

/**
 * An immutable Value Object representing a 2D coordinate on the grid.
 * Java Records are used here for automatic equals/hashCode and immutability.
 */
public record Position(int x, int y) {

    /**
     * Convenience method to check if this position is within bounds.
     */
    public boolean isValid(int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}