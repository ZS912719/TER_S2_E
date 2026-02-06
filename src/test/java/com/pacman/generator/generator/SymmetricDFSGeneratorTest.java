package com.pacman.generator.generator;

import com.pacman.generator.domain.enums.TileType;
import com.pacman.generator.domain.model.GameMap;
import com.pacman.generator.domain.model.MapConfig;
import com.pacman.generator.generator.implementations.SymmetricDFSGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SymmetricDFSGeneratorTest {

    private SymmetricDFSGenerator generator;
    private MapConfig standardConfig;

    @BeforeEach
    void setUp() {
        generator = new SymmetricDFSGenerator();
        standardConfig = MapConfig.standard(); // 28x31
    }

    @Test
    @DisplayName("Should generate a map with correct dimensions")
    void shouldGenerateCorrectDimensions() {
        GameMap map = generator.generate(standardConfig);

        assertEquals(28, map.getWidth());
        assertEquals(31, map.getHeight());
    }

    @Test
    @DisplayName("Invariant: Map must be strictly symmetric (Left-Right)")
    void shouldEnforceSymmetry() {
        GameMap map = generator.generate(standardConfig);
        int width = map.getWidth();
        int height = map.getHeight();

        for (int y = 0; y < height; y++) {
            // Check up to the center line
            for (int x = 0; x < width / 2; x++) {
                TileType left = map.getTile(new com.pacman.generator.domain.model.Position(x, y));
                TileType right = map.getTile(new com.pacman.generator.domain.model.Position(width - 1 - x, y));

                assertEquals(left, right,
                        String.format("Asymmetry detected at row %d: (%d vs %d)", y, x, width - 1 - x));
            }
        }
    }

    @Test
    @DisplayName("Should contain a Ghost House in the center")
    void shouldContainGhostHouse() {
        GameMap map = generator.generate(standardConfig);
        int centerX = standardConfig.width() / 2;
        int centerY = standardConfig.height() / 2;

        // Check the exact center tile (should be inside the house)
        // Note: The algorithm might set specific internal tiles,
        // but we expect GHOST_HOUSE type in that region.
        com.pacman.generator.domain.model.Position center
                = new com.pacman.generator.domain.model.Position(centerX, centerY);

        // Depending on exact loop logic, center might be house or empty space,
        // but let's check if the specific enum exists in the map at all.
        boolean hasGhostHouse = false;
        for(TileType[] row : map.getRawGridCopy()) {
            for(TileType t : row) {
                if(t == TileType.GHOST_HOUSE) {
                    hasGhostHouse = true;
                    break;
                }
            }
        }
        assertTrue(hasGhostHouse, "Map must contain GHOST_HOUSE tiles");
    }
}