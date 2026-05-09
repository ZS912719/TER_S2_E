package com.pacman.engine.ai.prediction;

import com.pacman.engine.ai.prediction.PacmanTrajectoryPredictor;
import com.pacman.engine.ai.prediction.PseudoNeuralPacmanPredictor;

public class SharedPredictors {

    private static final PacmanTrajectoryPredictor PACMAN_PREDICTOR =
            new PseudoNeuralPacmanPredictor();

    private SharedPredictors() {}

    public static PacmanTrajectoryPredictor getPacmanPredictor() {
        return PACMAN_PREDICTOR;
    }
}