package com.pacman.generator;

import java.util.ArrayList;

/*
Union-Find is a data structure that manages a collection of disjoint sets,
providing efficient operations to merge two sets (Union) and determine which set a specific element belongs to (Find).
 */
public class UnionFind {
    private ArrayList<Integer> nodes;
    private ArrayList<Integer> rank;
    public UnionFind(int size) {
        nodes = new ArrayList<Integer>(size);
        rank = new ArrayList<Integer>(size);
        for (int i = 0; i < size; i++) {
            nodes.add(i);
            rank.add(0);
        }
    }

    public void showNodes(){
        for (int i = 0; i < nodes.size(); i++) {
            System.out.print(nodes.get(i) + " ");
        }
        System.out.println();
    };

    public int find_root(int x) {
        int parent=nodes.get(x);
        if (parent != x) {
            nodes.set(x, find_root(parent));
        }
        return nodes.get(x);
    }

    public boolean union(int x, int y) {
        int rootX = find_root(x);
        int rootY = find_root(y);
        if (rootX == rootY) {
            return false;
        }
        if (rank.get(rootX) < rank.get(rootY)) {
            nodes.set(rootX, rootY);
        } else if (rank.get(rootX) > rank.get(rootY)) {
            nodes.set(rootY, rootX);
        } else {
            nodes.set(rootY, rootX);
            rank.set(rootX, rank.get(rootX) + 1);
        }
        return true;
    }


}
