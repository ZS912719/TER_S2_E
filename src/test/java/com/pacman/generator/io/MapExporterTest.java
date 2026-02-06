package com.pacman.generator.io;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pacman.generator.domain.enums.TileType;
import com.pacman.generator.domain.model.GameMap;
import com.pacman.generator.domain.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapExporterTest {

    @Test
    @DisplayName("Should export GameMap to valid JSON format")
    void shouldExportValidJson() throws Exception {
        // 1. Setup - Create a small deterministic map
        int width = 5;
        int height = 5;
        GameMap map = new GameMap(width, height);

        // Manually place some tiles
        // # # # # #
        // # . P . #
        // # # # # #
        map.setTile(new Position(0,0), TileType.WALL);
        map.setTile(new Position(1,1), TileType.PATH);
        map.setTile(new Position(2,1), TileType.PATH); // "P" logic is generic here

        // 2. Execute
        MapExporter exporter = new MapExporter();
        String jsonOutput = exporter.exportToJson(map);

        // 3. Verify
        assertNotNull(jsonOutput);

        // Parse back using ObjectMapper to ensure validity
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(jsonOutput);

        assertEquals(width, root.get("width").asInt());
        assertEquals(height, root.get("height").asInt());
        assertTrue(root.get("grid").isArray());
        assertEquals(height, root.get("grid").size());

        // Verify a specific string row
        String row0 = root.get("grid").get(0).asText();
        assertTrue(row0.contains("#"), "Row 0 should contain walls");
    }
}