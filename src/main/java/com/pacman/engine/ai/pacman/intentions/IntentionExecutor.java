package com.pacman.engine.ai.pacman.intentions;

import java.util.List;

import com.pacman.engine.entities.Pacman;

import java.util.LinkedList;

public class IntentionExecutor {
    Pacman pacman;
    private List<String> intentions = new LinkedList<>();

    public IntentionExecutor(Pacman pacman) {
        this.pacman = pacman;
    }

    public void enqueue(List<String> plan){
        intentions.addAll(plan);
        if (intentions.isEmpty()) {
            return;
        }

        for(String intention: intentions){
            //TODO
        }
    }
}
