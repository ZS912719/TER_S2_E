package com.pacman.generator.domain.enums;

/**
 * Represents the type of a specific cell in the grid.
 * <p>
 * This enum encapsulates the state of a tile and its visual representation
 * for debugging purposes.
 * </p>
 */
public enum TileType {
    /** Represents a solid barrier that cannot be traversed. */
    WALL('#', false),

    /** Represents a walkable corridor. */
    PATH('.', true),

    /** * Represents the specific area reserved for ghosts.
     * Usually inaccessible to the player directly.
     */
    GHOST_HOUSE('=', false),

    /** * Represents the warp tunnel entrance/exit.
     * Logically acts as a path but implies coordinate wrapping.
     */
    TUNNEL('T', true),
    
    /** Represents an uninitialized or void state. */
    EMPTY(' ', false);

    private final char symbol;
    private final boolean isWalkable;

    TileType(char symbol, boolean isWalkable) {
        this.symbol = symbol;
        this.isWalkable = isWalkable;
    }

    public char getSymbol() {
        return symbol;
    }

    public boolean isWalkable() {
        return isWalkable;
    }
}