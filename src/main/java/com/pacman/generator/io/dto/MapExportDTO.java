package com.pacman.generator.io.dto;

import java.util.List;

/**
 * Data Transfer Object for Map Serialization.
 * <p>
 * This record decouples the internal domain representation (GameMap)
 * from the external JSON format.
 * </p>
 *
 * @param width The width of the map.
 * @param height The height of the map.
 * @param grid The 2D grid represented as characters (e.g., "#", ".", "T").
 */
public record MapExportDTO(
        int width,
        int height,
        List<String> grid // List of Strings is often cleaner in JSON than char[][]
) {}