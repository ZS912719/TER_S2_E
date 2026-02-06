package com.pacman.generator.generator.implementations;

import com.pacman.generator.domain.enums.TileType;
import com.pacman.generator.domain.model.GameMap;
import com.pacman.generator.domain.model.MapConfig;
import com.pacman.generator.domain.model.Position;
import com.pacman.generator.domain.service.IMapGenerator;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * A concrete implementation of IMapGenerator using a Symmetric Recursive Backtracker.
 * <p>
 * This algorithm works by:
 * 1. Treating the grid as a graph of walls.
 * 2. Utilizing a randomized Depth-First Search (DFS) to carve paths.
 * 3. Enforcing strict Left-Right symmetry during the carving process.
 * 4. Post-processing to add loops (making the graph imperfect) and tunnels.
 * </p>
 */
@Slf4j
public class SymmetricDFSGenerator implements IMapGenerator {

    private static final Random RANDOM = new Random();
    // Directions: Up, Right, Down, Left
    private static final int[][] DIRECTIONS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

    @Override
    public GameMap generate(MapConfig config) {
        log.info("Starting map generation. Size: {}x{}", config.width(), config.height());

        GameMap map = new GameMap(config.width(), config.height());

        // 1. Initialize logic: Fill with Walls is done by GameMap constructor (implicitly EMPTY, we treat as WALL logic)
        // actually, let's explicitly fill with WALL for clarity in this algorithm
        fillWithWalls(map);

        // 2. Carve the Ghost House (Center Box)
        // This marks these tiles as processed so the maze generator avoids them.
        carveGhostHouse(map, config);

        // 3. Generate the Maze using Symmetric DFS
        // We only generate for the Left Half + Center Axis.
        generateSymmetricMaze(map, config);

        // 4. Carve Tunnels (Left and Right edges)
        carveTunnels(map, config);

        // 5. Post-Processing: Remove random walls to create loops (Imperfect Graph)
        addRandomLoops(map, config);

        log.info("Map generation completed.");
        return map;
    }

    private void fillWithWalls(GameMap map) {
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                map.setTile(new Position(x, y), TileType.WALL);
            }
        }
    }

    /**
     * Carves out the central ghost house and ensures symmetry.
     */
    private void carveGhostHouse(GameMap map, MapConfig config) {
        int centerX = config.width() / 2;
        int centerY = config.height() / 2;

        // Calculate bounds (centered)
        int startX = centerX - (config.ghostHouseWidth() / 2);
        int startY = centerY - (config.ghostHouseHeight() / 2);
        int endX = startX + config.ghostHouseWidth();
        int endY = startY + config.ghostHouseHeight();

        log.debug("Carving Ghost House from ({},{}) to ({},{})", startX, startY, endX, endY);

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {
                // Determine if this is a wall (border of house) or inside
                boolean isBorder = x == startX || x == endX - 1 || y == startY || y == endY - 1;
                TileType type = isBorder ? TileType.WALL : TileType.GHOST_HOUSE;

                // For the "Door" usually at the top center
                if (y == startY && (x == centerX || x == centerX - 1)) {
                    type = TileType.GHOST_HOUSE; // Simple door logic
                }

                map.setTile(new Position(x, y), type);
            }
        }
    }

    /**
     * Core Algorithm: Randomized DFS on the Left Hemisphere.
     */
    private void generateSymmetricMaze(GameMap map, MapConfig config) {
        // Stack for backtracking
        Deque<Position> stack = new ArrayDeque<>();

        // Start position: (1, 1) top-left corner
        Position start = new Position(1, 1);
        carveSymmetric(map, start);
        stack.push(start);

        // The effective width for generation is roughly half.
        // We stop slightly before the exact center to prevent overlap issues,
        // or we handle center connection explicitly.
        // Here we iterate on the left half.
        int maxGenX = (config.width() / 2) - 1;

        while (!stack.isEmpty()) {
            Position current = stack.peek();

            // Get valid unvisited neighbors
            // Step is 2 because we jump over a wall to the next cell
            List<Position> neighbors = getUnvisitedNeighbors(map, current, config, maxGenX);

            if (!neighbors.isEmpty()) {
                // Choose random neighbor
                Position next = neighbors.get(RANDOM.nextInt(neighbors.size()));

                // 1. Remove wall between Current and Next
                Position wallPos = getWallBetween(current, next);
                carveSymmetric(map, wallPos);

                // 2. Mark Next as visited (Carve it)
                carveSymmetric(map, next);

                stack.push(next);
            } else {
                stack.pop();
            }
        }
    }

    /**
     * Helper to modify a tile and its mirror simultaneously.
     */
    private void carveSymmetric(GameMap map, Position pos) {
        // Set Left side
        map.setTile(pos, TileType.PATH);

        // Set Right side (Mirror)
        Position mirrorPos = new Position(map.getWidth() - 1 - pos.x(), pos.y());
        map.setTile(mirrorPos, TileType.PATH);
    }

    /**
     * Gets valid neighbors for the DFS algorithm (2 steps away).
     */
    private List<Position> getUnvisitedNeighbors(GameMap map, Position p, MapConfig config, int maxGenX) {
        List<Position> neighbors = new ArrayList<>();

        for (int[] dir : DIRECTIONS) {
            int nx = p.x() + (dir[0] * 2);
            int ny = p.y() + (dir[1] * 2);
            Position neighbor = new Position(nx, ny);

            // Bounds Check
            // We restrict X to the left half (<= maxGenX + 1 to allow touching center)
            // But we must be careful not to enter Ghost House or go out of bounds
            if (nx > 0 && nx <= maxGenX + 1 && ny > 0 && ny < config.height() - 1) {

                // Check if unvisited (still a WALL)
                if (map.getTile(neighbor) == TileType.WALL) {

                    // Critical: Check if the intermediate wall or target is part of Ghost House
                    Position wallBetween = getWallBetween(p, neighbor);
                    if (!isRestricted(map, neighbor) && !isRestricted(map, wallBetween)) {
                        neighbors.add(neighbor);
                    }
                }
            }
        }
        return neighbors;
    }

    /**
     * Checks if a position is in a restricted area (like Ghost House internals).
     */
    private boolean isRestricted(GameMap map, Position p) {
        TileType type = map.getTile(p);
        return type == TileType.GHOST_HOUSE;
    }

    private Position getWallBetween(Position a, Position b) {
        return new Position((a.x() + b.x()) / 2, (a.y() + b.y()) / 2);
    }

    /**
     * Hard-codes the tunnel on the specified row (usually middle).
     */
    private void carveTunnels(GameMap map, MapConfig config) {
        int tunnelY = config.height() / 2 - 2; // Offset slightly above center usually
        // Ensure tunnel is within bounds and not hitting ghost house center directly
        // Pacman usually has tunnel at specific row. Let's pick a valid row near center.
        tunnelY = 14; // Standard Pacman tunnel row

        if (tunnelY >= config.height()) tunnelY = config.height() / 2;

        // Carve from x=0 to... say 5, and width-5 to width.
        // Or strictly set the tunnel entrance.

        map.setTile(new Position(0, tunnelY), TileType.TUNNEL);
        map.setTile(new Position(config.width()-1, tunnelY), TileType.TUNNEL);

        // Ensure path leads to tunnel
        for (int x = 1; x < 5; x++) {
            carveSymmetric(map, new Position(x, tunnelY));
        }
    }

    /**
     * Post-processing: Randomly remove internal walls to create cycles.
     */
    private void addRandomLoops(GameMap map, MapConfig config) {
        // "Sparsity" factor: Chance to remove a wall.
        // Higher = more open map. 0.05 is decent for Pacman-like corridors.
        double sparsity = 0.10;

        int maxGenX = (config.width() / 2) - 1;

        for (int y = 2; y < config.height() - 2; y++) {
            for (int x = 2; x <= maxGenX; x++) {
                Position pos = new Position(x, y);

                // If it is a wall, and surrounded by paths efficiently, maybe break it?
                // Simple logic: If it's a wall, randomly break it if it connects two paths.
                if (map.getTile(pos) == TileType.WALL) {
                    if (RANDOM.nextDouble() < sparsity) {
                        // Ensure we don't break ghost house walls
                        if (!isRestricted(map, pos)) {
                            carveSymmetric(map, pos);
                        }
                    }
                }
            }
        }
    }
}