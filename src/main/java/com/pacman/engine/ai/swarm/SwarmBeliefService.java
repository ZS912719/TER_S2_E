package com.pacman.engine.ai.swarm;

import com.pacman.engine.GameState;
import com.pacman.engine.ai.core.GhostAIType;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.MazeMap;

import java.util.List;

public class SwarmBeliefService {

    public void updateBeliefs(GameState state) {
        MazeMap maze = state.getMazeMap();

        List<Ghost> swarms = state.getGhosts().stream()
                .filter(g -> g.getAiType() == GhostAIType.SWARM)
                .toList();

        for (Ghost swarm : swarms) {
            Integer lastKnown = swarm.getLastKnownPacmanNode();

            if (lastKnown != null && swarm.getTicksSincePacmanSeen() == 0) {
                swarm.getBeliefMap().setCertainPosition(lastKnown);
            } else if (!swarm.getBeliefMap().isEmpty()) {
                swarm.getBeliefMap().spread(maze);
            }
        }
    }
}