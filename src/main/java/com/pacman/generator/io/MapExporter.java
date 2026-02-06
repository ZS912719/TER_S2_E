package com.pacman.generator.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.pacman.generator.domain.model.GameMap;
import com.pacman.generator.domain.model.Position;
import com.pacman.generator.io.dto.MapExportDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for converting the GameMap domain entity into JSON.
 */
@Slf4j
public class MapExporter {

    private final ObjectMapper objectMapper;

    public MapExporter() {
        this.objectMapper = new ObjectMapper();
        // Enable pretty-printing for better human readability
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Serializes a GameMap object to a JSON string.
     *
     * @param map The domain map entity.
     * @return A formatted JSON string.
     * @throws RuntimeException if serialization fails.
     */
    public String exportToJson(GameMap map) {
        log.debug("Starting JSON export for map {}x{}", map.getWidth(), map.getHeight());

        try {
            MapExportDTO dto = convertToDTO(map);
            return objectMapper.writeValueAsString(dto);
        } catch (Exception e) {
            log.error("Failed to serialize map to JSON", e);
            throw new RuntimeException("JSON Serialization failed", e);
        }
    }

    /**
     * Internal mapping logic from Domain Entity to DTO.
     */
    private MapExportDTO convertToDTO(GameMap map) {
        List<String> gridData = new ArrayList<>(map.getHeight());

        for (int y = 0; y < map.getHeight(); y++) {
            StringBuilder rowBuilder = new StringBuilder();
            for (int x = 0; x < map.getWidth(); x++) {
                // Retrieve the symbol from the TileType enum
                char symbol = map.getTile(new Position(x, y)).getSymbol();
                rowBuilder.append(symbol);
            }
            gridData.add(rowBuilder.toString());
        }

        return new MapExportDTO(
                map.getWidth(),
                map.getHeight(),
                gridData
        );
    }
}