package com.pacman.generator.domain.model;

import com.pacman.generator.domain.enums.TileType;
import java.util.Arrays;

/**
 * The Domain Entity representing the generated game map.
 * <p>
 * It serves as the container for the grid data and provides
 * safe access methods.
 * </p>
 */
public class GameMap {
    private final int width;
    private final int height;
    private final TileType[][] grid;

    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new TileType[height][width];

        // Initialize grid with EMPTY to distinguish from explicit WALLs
        for (TileType[] row : grid) {
            Arrays.fill(row, TileType.EMPTY);
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /**
     * Safely sets a tile at a specific position.
     * @param pos The target position.
     * @param type The type of tile to place.
     * @throws IllegalArgumentException if position is out of bounds.
     */
    public void setTile(Position pos, TileType type) {
        if (!pos.isValid(width, height)) {
            throw new IllegalArgumentException("Position out of bounds: " + pos);
        }
        grid[pos.y()][pos.x()] = type;
    }

    public TileType getTile(Position pos) {
        if (!pos.isValid(width, height)) {
            return TileType.EMPTY; // Fail-safe default
        }
        return grid[pos.y()][pos.x()];
    }

    /**
     * Returns a copy of the raw grid to prevent external mutation
     * of the internal structure without using setters.
     */
    public TileType[][] getRawGridCopy() {
        return Arrays.stream(grid)
                .map(TileType[]::clone)
                .toArray(TileType[][]::new);
    }
}