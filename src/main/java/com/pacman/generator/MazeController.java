package com.pacman.generator;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MazeController {

    @GetMapping("/generateMaze")
    public String generateMaze(
            @RequestParam(defaultValue = "14") int width,
            @RequestParam(defaultValue = "15") int height,
            @RequestParam(defaultValue = "42") long seed) {
        
        Maze maze = new Maze(width, height);
        MazeGenerator generator = new MazeGenerator(maze, seed);
        JSONGenerator jsonGenerator = new JSONGenerator(generator);
        jsonGenerator.exportToJson();
        
        return jsonGenerator.getOutput();
    }
}
