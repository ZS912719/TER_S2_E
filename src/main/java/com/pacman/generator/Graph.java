package com.pacman.generator;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Graph {
    @Getter
    protected int width;
    @Getter
    protected int height;
    @Getter
    protected List<Node> nodes;
    @Getter
    protected Set<Edge> edges;
    @Getter
    @Setter
    protected UnionFind unionFind;

    public Graph(int width, int height) {
        this.width = width;
        this.height = height;
        this.nodes = new ArrayList<>(width * height);
        this.edges = new HashSet<>();
        this.unionFind = new UnionFind(this.nodes);
    }

    void addEdge(Edge e){
        this.edges.add(e);
    }

    long getDegreeOfNode(int nodeIndex) {
        return edges.stream().filter(e -> e.u() == nodeIndex || e.v() == nodeIndex).count();
    }
}
