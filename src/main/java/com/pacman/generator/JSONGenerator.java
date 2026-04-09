package com.pacman.generator;

import lombok.Getter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JSONGenerator {
    @Getter
    final long seed;
    boolean[][] finalGrid;
    int expandedWidth;
    int expandedHeight;
    @Getter
    String output;

    public JSONGenerator(MazeGenerator mazeGenerator) {
        this.seed = mazeGenerator.getSeed();
        this.finalGrid = mazeGenerator.getFinalGrid();
        this.expandedHeight = mazeGenerator.getExpandedHeight();
        this.expandedWidth = mazeGenerator.getExpandedWidth();
    }

    public void exportToJson() {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"seed\": ").append(seed).append(",\n");
        json.append("  \"size\": {\"width\": ").append(expandedWidth).append(", \"height\": ").append(expandedHeight).append("},\n");
        json.append("  \"nodes\": [\n");

        for (int r = 0; r < expandedHeight; r++) {
            for (int c = 0; c < expandedWidth; c++) {
                int nodeId = r * expandedWidth + c;
                boolean isWall = !finalGrid[r][c];
                json.append("    {\"id\": ").append(nodeId)
                        .append(", \"x\": ").append(c)
                        .append(", \"y\": ").append(r)
                        .append(", \"isWall\": ").append(isWall).append("}");

                if (r < expandedHeight - 1 || c < expandedWidth - 1) json.append(",");
                json.append("\n");
            }
        }
        json.append("  ],\n");

        json.append("  \"edges\": [\n");
        List<String> edgeStrings = new ArrayList<>();

        for (int r = 0; r < expandedHeight; r++) {
            for (int c = 0; c < expandedWidth; c++) {
                if (!finalGrid[r][c]) continue;

                int currentId = r * expandedWidth + c;

                if (c < expandedWidth - 1 && finalGrid[r][c + 1]) {
                    int rightId = r * expandedWidth + (c + 1);
                    edgeStrings.add("    [" + currentId + ", " + rightId + "]");
                }
                if (r < expandedHeight - 1 && finalGrid[r + 1][c]) {
                    int downId = (r + 1) * expandedWidth + c;
                    edgeStrings.add("    [" + currentId + ", " + downId + "]");
                }
            }
        }

        int corridorY = expandedHeight / 2;
        int leftWarpId = corridorY * expandedWidth;
        int rightWarpId = corridorY * expandedWidth + (expandedWidth - 1);
        edgeStrings.add("    [" + leftWarpId + ", " + rightWarpId + "]");

        json.append(String.join(",\n", edgeStrings));
        json.append("\n  ]\n");
        json.append("}");

        this.output = json.toString();
    }

    public String generateJSONFile() {
        exportToJson();
        try {
            // Ensure the Gallery directory exists
            File galleryDir = new File("Gallery");
            if (!galleryDir.exists()) {
                galleryDir.mkdirs();
            }

            // Find the next available filename by auto-incrementing
            int fileNumber = 1;
            File file;
            do {
                file = new File(galleryDir, "pacman_maze_" + fileNumber + ".json");
                fileNumber++;
            } while (file.exists());

            // Write the JSON output to the new file
            FileWriter writer = new FileWriter(file);
            writer.write(output);
            writer.close();
            
            System.out.println("Generated new maze file: " + file.getPath());
            return output;
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return "Error when generating json";
    }
}
