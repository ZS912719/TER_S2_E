package com.pacman.engine.ai.prediction;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Ghost;

import java.util.Optional;

public interface PacmanTrajectoryPredictor {
    Optional<Integer> predictFutureNode(Ghost ghost, GameState state, int stepsAhead);
}