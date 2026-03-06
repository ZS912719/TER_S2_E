package com.pacman.generator;

import java.util.List;

/*
Union-Find is a data structure that manages a collection of disjoint sets,
providing efficient operations to merge two sets (Union) and determine which set a specific element belongs to (Find).
 */
public class UnionFind {

    private List<Node> nodes;
    //private ArrayList<Integer> rank;
    public UnionFind(List<Node> nodes) {
        this.nodes = nodes;
    }
/*
    public void showNodes(){
        for (int i = 0; i < nodes.size(); i++) {
            System.out.print(nodes.get(i) + " ");
        }
        System.out.println();
    };*/

    public Node find_root(int x) {
        Node node=nodes.get(x);
        if(node.getParent()!= node){
            node.setParent(find_root(node.getParent().getId()));
        }
        return node.getParent();
    }

    public boolean union(int x, int y) {
        Node rootX = find_root(x);
        Node rootY = find_root(y);
        if (rootX == rootY) {
            return false;
        }
        if (rootX.getRank() < rootY.getRank()) {
            rootX.setParent(rootY);
        } else if (rootX.getRank()  > rootY.getRank()) {
            rootY.setParent(rootX);
        } else {
            rootY.setParent(rootX);
            rootX.setRank(rootX.getRank() + 1);
        }
        return true;
    }


}
