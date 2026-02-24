package maze_generator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        int width = 15;
        int height = 17;
        width = (width - 1) / 2;
        height = (height - 1) / 2;
        maze_generator generator = new maze_generator(width, height);

 

        String jsonOutput = generator.exportToJson();
        try {
            Files.writeString(Paths.get("Gallery/pacman_maze.json"), jsonOutput);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }

    }

    }
