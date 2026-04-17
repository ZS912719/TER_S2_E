// src/main/java/com/pacman/server/MazeService.java
package com.pacman.generator.service;

import com.pacman.generator.JSONGenerator;
import com.pacman.generator.Maze;
import com.pacman.generator.MazeGenerator;
import com.pacman.generator.dao.MazeDao;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class MazeService {
    private final MazeDao mazeDao;

    public String generateAndSaveMaze(int w, int h, long seed) {
        //int width=w/2;
        //int height=h/2;

        Maze maze = new Maze(width, height);
        MazeGenerator generator = new MazeGenerator(maze, seed);
        JSONGenerator jsonGenerator = new JSONGenerator(generator);
        
        String jsonOutput = jsonGenerator.generateJSONString();
        
        saveToLocalGallery(jsonOutput);
        mazeDao.saveMaze(jsonOutput);
        
        return jsonOutput;
    }

    private void saveToLocalGallery(String output) {
        try {
            File galleryDir = new File("Gallery");
            if (!galleryDir.exists()) {
                galleryDir.mkdirs();
            }

            int fileNumber = 1;
            File file;
            do {
                file = new File(galleryDir, "pacman_maze_" + fileNumber + ".json");
                fileNumber++;
            } while (file.exists());

            try (FileWriter writer = new FileWriter(file)) {
                writer.write(output);
            }
            System.out.println("Generated new maze file: " + file.getPath());
        } catch (IOException e) {
            System.err.println("Error saving file: " + e.getMessage());
        }
    }

    public String getLatestMaze() {
        return mazeDao.getLatestMaze();
    }

    public String getMaze(long seed, int width, int height) {
        return mazeDao.getMaze(seed,width,height);
    }
    public String generateAndGetMaze(long seed, int width, int height){
        String existing = getMaze(seed, width, height);
        if (existing != null && !existing.equals("{}")) {
            return existing;
        }
        return generateAndSaveMaze(width, height, seed);
    }
}