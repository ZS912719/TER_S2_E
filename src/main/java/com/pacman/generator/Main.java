package com.pacman.generator;

import com.pacman.generator.domain.model.GameMap;
import com.pacman.generator.domain.model.MapConfig;
import com.pacman.generator.domain.model.Position;
import com.pacman.generator.domain.service.IMapGenerator;
import com.pacman.generator.generator.implementations.SymmetricDFSGenerator;
import com.pacman.generator.io.MapExporter;
import lombok.extern.slf4j.Slf4j;

/**
 * Application Entry Point.
 * <p>
 * Orchestrates the generation pipeline: Config -> Generator -> Export.
 * </p>
 */
@Slf4j
public class Main {

    public static void main(String[] args) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("=== Pac-Man Map Generator Initialized ===");

            // 1. Configuration Strategy
            // We use the standard 28x31 layout
            MapConfig config = MapConfig.standard();
            log.info("Configuration loaded: {}x{}", config.width(), config.height());

            // 2. Dependency Injection (Manual wiring for simplicity)
            // In a Spring app, this would be @Autowired
            IMapGenerator generator = new SymmetricDFSGenerator();
            MapExporter exporter = new MapExporter();

            // 3. Execution Phase
            log.info("Executing generation algorithm...");
            GameMap map = generator.generate(config);

            // 4. Export Phase
            String jsonOutput = exporter.exportToJson(map);

            // 5. Output Results
            printPreview(map); // Visual debug for the developer

            System.out.println("\n--- FINAL JSON OUTPUT ---");
            System.out.println(jsonOutput);
            System.out.println("-------------------------\n");

            log.info("Generation completed successfully in {}ms", System.currentTimeMillis() - startTime);

        } catch (Exception e) {
            log.error("Fatal error during map generation", e);
            System.exit(1);
        }
    }

    /**
     * Helper to visualize the map directly in the console logs.
     * strictly for debugging/verification purposes.
     */
    private static void printPreview(GameMap map) {
        System.out.println("\n--- MAP PREVIEW ---\n");
        for (int y = 0; y < map.getHeight(); y++) {
            StringBuilder line = new StringBuilder();
            for (int x = 0; x < map.getWidth(); x++) {
                // Add spacing for visual clarity in console (aspect ratio correction)
                line.append(map.getTile(new Position(x, y)).getSymbol()).append(" ");
            }
            System.out.println(line);
        }
    }
}