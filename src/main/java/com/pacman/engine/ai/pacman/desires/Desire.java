package com.pacman.engine.ai.pacman.desires;

import java.util.List;

public interface Desire {
    boolean shouldActivate();
    boolean isSatisfied();
    List<String> generatePlan();
}