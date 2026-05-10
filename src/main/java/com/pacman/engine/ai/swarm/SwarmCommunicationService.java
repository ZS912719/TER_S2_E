package com.pacman.engine.ai.swarm;

import com.pacman.engine.ai.core.GhostAIType;
import com.pacman.engine.entities.Ghost;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class SwarmCommunicationService {

    private static final int MAX_MEMORY_TICKS = 80;

    public void sharePacmanMemory(List<Ghost> ghosts) {
        List<Ghost> swarms = ghosts.stream()
                .filter(g -> g.getAiType() == GhostAIType.SWARM)
                .toList();

        Optional<Ghost> bestInformer = swarms.stream()
                .filter(g -> g.getLastKnownPacmanNode() != null)
                .filter(g -> g.getTicksSincePacmanSeen() <= MAX_MEMORY_TICKS)
                .min(Comparator.comparingInt(Ghost::getTicksSincePacmanSeen));

        if (bestInformer.isEmpty()) {
            return;
        }

        int sharedPacmanNode = bestInformer.get().getLastKnownPacmanNode();
        int sharedTicks = bestInformer.get().getTicksSincePacmanSeen();

        for (Ghost swarm : swarms) {
            swarm.setLastKnownPacmanNode(sharedPacmanNode);
            swarm.setTicksSincePacmanSeen(sharedTicks);
        }
    }
}