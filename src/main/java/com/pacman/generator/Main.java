package com.pacman.generator;

public class Main {
    public static void main(String[] args) {
        int width = 7;
        int height = 8;
        MazeGenerator generator = new MazeGenerator(width, height);

        String jsonOutput = generator.exportToJson();
        System.out.println(jsonOutput);

    }
}