package com.pacman.engine.ai.pacman.interpretors;

import com.pacman.engine.ai.pacman.beliefs.BeliefBase;

public interface LogicalExpression {
    boolean evaluate(BeliefBase beliefs);
}
