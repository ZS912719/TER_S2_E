package com.pacman.generator.domain.service;

import com.pacman.generator.domain.model.GameMap;
import com.pacman.generator.domain.model.MapConfig;

/**
 * Strategy interface for map generation algorithms.
 * <p>
 * Implementations of this interface should handle the specific logic
 * of placing walls, paths, and enforcing symmetry.
 * </p>
 */
public interface IMapGenerator {

    /**
     * Generates a fully populated GameMap based on the provided configuration.
     * * @param config The configuration parameters (dimensions, seed, etc.)
     * @return A valid, populated GameMap instance.
     */
    GameMap generate(MapConfig config);
}