package com.pacman.engine.ai.pacman;

import java.util.List;

import com.pacman.engine.GameState;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.ai.pacman.beliefs.BeliefBase;
import com.pacman.engine.ai.pacman.desires.Desire;
import com.pacman.engine.ai.pacman.intentions.IntentionExecutor;

public class TacticalAI implements PacmanAI {

    BeliefBase beliefs;
    List<Desire> desires;
    IntentionExecutor intentionExecutor;

    @Override
    public Direction getNextDirection(Pacman pacman, GameState state) {
        return null; //TODO
    }
}
