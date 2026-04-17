package com.pacman.generator;

public class Main {
    public static void main(String[] args) {
        Maze maze = new Maze(14,15);
        MazeGenerator generator = new MazeGenerator(maze,42);
        JSONGenerator jsonGenerator = new JSONGenerator(generator);
        jsonGenerator.generateJSONFile();
    }
}
