package com.pacman.engine.ai.pacman.interpretors;

import com.pacman.engine.ai.pacman.beliefs.BeliefBase;

public class And implements LogicalExpression {
    private final LogicalExpression left;
    private final LogicalExpression right;

    public And(LogicalExpression left, LogicalExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean evaluate(BeliefBase beliefs) {
        return left.evaluate(beliefs) && right.evaluate(beliefs);
    }
}
