package com.pacman.generator;

import lombok.Getter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Graph {
    @Getter
    private int width;
    @Getter
    private int height;
    private List<Node> nodes;
    private Set<Edge> edges;
    private UnionFind unionFind;

    public Graph(int width, int height) {
        this.width = width;
        this.height = height;
        this.nodes = new ArrayList<>(width * height);
        this.edges = new HashSet<>();
        this.unionFind = new UnionFind(this.nodes);
    }
}
