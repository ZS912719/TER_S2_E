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
    @Getter
    @Setter
    private Node parent;
    @Getter
    @Setter
    private int degree;

    public Node(int id, boolean isProtected) {
        this.id = id;
        this.parent = this;
        this.isProtected = isProtected;
        this.rank = 0;
        this.degree = 0;
    }

}
