package com.pacman.generator;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class Maze extends Graph {
    @Getter
    List<Edge> allPossibleEdges;

    public Maze(int width, int height) {
        super(width, height);
        this.allPossibleEdges = new ArrayList<>();
        setupNodes();
        setAllPossibleEdges();
    }

    void setupNodes() {
        int midY = height / 2;
        int midX = width / 2;

        int houseTop = midY - 1;
        int houseLeft = midX - 2;
        int houseRight = midX + 1;

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                int id = r * width + c;

                boolean protectedZone = (r >= houseTop - 1 && r <= midY + 2 && c >= houseLeft && c <= houseRight);

                if (c == midX && (r == houseTop - 1 || r == midY + 2)) {
                    protectedZone = false;
                }

                nodes.add(new Node(id, protectedZone));
            }
        }
    }

    void setAllPossibleEdges() {
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width / 2; c++) {
                int current = r * width + c;

                if (c < (width / 2) - 1) {
                    int next = current + 1;
                    if (!nodes.get(current).isProtected() && !nodes.get(next).isProtected()) {
                        allPossibleEdges.add(new Edge(current, next));
                    }
                }
                if (r < height - 1) {
                    int below = current + width;
                    if (!nodes.get(current).isProtected() && !nodes.get(below).isProtected()) {
                        allPossibleEdges.add(new Edge(current, below));
                    }
                }
            }
        }
    }
}
