package com.pacman.generator.domain.model;

/**
 * Encapsulates all configuration parameters for map generation.
 * This decouples the generation logic from specific constants.
 */
public record MapConfig(
        int width,
        int height,
        int ghostHouseWidth,
        int ghostHouseHeight
) {
    /**
     * Returns the standard Pac-Man configuration (28x31).
     * The Ghost House is typically a 6x5 or 8x5 box in the center.
     */
    public static MapConfig standard() {
        return new MapConfig(28, 31, 8, 5);
    }
}