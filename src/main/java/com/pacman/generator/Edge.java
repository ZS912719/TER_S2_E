package com.pacman.generator;

public record Edge(int u, int v) {
    public Edge {
        if (u > v) {
            int temp = u;
            u = v;
            v = temp;
        }
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(u * 31 + v);
    }
}
