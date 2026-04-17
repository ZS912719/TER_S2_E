package com.pacman.generator.controller; 

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pacman.generator.service.MazeService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MazeController {

    private final MazeService mazeService;

    @GetMapping("/generateMaze")
    public String generateMaze(
            @RequestParam(defaultValue = "29") int width,
            @RequestParam(defaultValue = "31") int height,
            @RequestParam(defaultValue = "42") long seed) {
        return mazeService.generateAndGetMaze(seed,width,height);
    }

    @GetMapping("/latest")
    public String getLatestMaze() {
        return mazeService.getLatestMaze();
    }

    @GetMapping("/getMaze")
    public String getMaze(
        @RequestParam(defaultValue = "29") int width,
        @RequestParam(defaultValue = "31") int height,
        @RequestParam(defaultValue = "42") long seed) {
            return mazeService.getMaze(seed,width,height);
    }
}