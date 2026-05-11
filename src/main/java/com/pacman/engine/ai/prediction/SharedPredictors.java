package com.pacman.engine.ai.prediction;

public class SharedPredictors {

    private static final PacmanTrajectoryPredictor PACMAN_PREDICTOR =
            new PseudoNeuralPacmanPredictor();

    private SharedPredictors() {}

    public static PacmanTrajectoryPredictor getPacmanPredictor() {
        return PACMAN_PREDICTOR;
    }
}