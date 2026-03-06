package com.pacman.generator;

public class Main {
    public static void main(String[] args) {
        int width = 14;
        int height = 15;
        MazeGenerator generator = new MazeGenerator(width, height);

        String jsonOutput = generator.exportToJson();
        System.out.println(jsonOutput);

        String dotOutput = generator.exportToJson();
        //System.out.println(dotOutput);
    }
}