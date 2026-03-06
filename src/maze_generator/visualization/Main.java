package maze_generator.visualization;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        try {
            // Path
            String jsonPath = (args.length >= 1) ? args[0] : "Gallery/pacman_maze.json";

            // Parser
            MazeData data = MazeJsonParser.parse(jsonPath);

            // ASCII
            String ascii = MazeAsciiRenderer.renderFromEdges(data.width, data.height, data.edges);

            // Console
            System.out.println("=== Maze from JSON: " + jsonPath + " ===");
            System.out.println("Width=" + data.width + " Height=" + data.height + " Edges=" + data.edges.size());
            System.out.println(ascii);

            // Save Option : *.txt
            if (args.length >= 2) {
                String outPath = args[1];
                Files.createDirectories(Path.of(outPath).getParent());
                Files.writeString(Path.of(outPath), ascii);
                System.out.println("Saved ASCII to: " + outPath);
            }

        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
            System.err.println("\nUsage:");
            System.err.println("  java ... maze_generator.Main <jsonPath> [outTxtPath]");
            System.err.println("Example:");
            System.err.println("  java ... maze_generator.Main Proto/examples/best_maze.json Gallery/best_ascii.txt");
        }
    }
}

