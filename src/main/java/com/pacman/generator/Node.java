package com.pacman.generator;
import lombok.Getter;
import lombok.Setter;

public class Node {
    @Getter
    private int id;
    @Getter
    boolean isProtected;
    @Getter
    @Setter
    int rank;
    @Getter @Setter private Node parent;



    public Node(int id,boolean isP) {
        this.id = id;
        this.parent = this;
        this.isProtected=isP;
        this.rank = 0;
    }

    public boolean isProtected() {
        return isProtected;
    }
}
