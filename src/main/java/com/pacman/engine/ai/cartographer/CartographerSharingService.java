package com.pacman.engine.ai.cartographer;

import com.pacman.engine.ai.core.GhostAIType;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.model.MazeMap;

import java.util.List;

public class CartographerSharingService {

    private final int sharingRadius;

    public CartographerSharingService(int sharingRadius) {
        this.sharingRadius = sharingRadius;
    }

    public void shareFromCartographers(List<Ghost> ghosts, MazeMap maze) {
        List<Ghost> cartographers = ghosts.stream()
                .filter(g -> g.getAiType() == GhostAIType.CARTOGRAPHER)
                .toList();

        for (Ghost cartographer : cartographers) {
            for (Ghost other : ghosts) {
                if (other == cartographer) continue;

                int distance = maze.manhattanDistance(
                        cartographer.getNodeId(),
                        other.getNodeId()
                );

                if (distance <= sharingRadius) {
                    cartographer.getInternalMap().merge(other.getInternalMap());
                    other.getInternalMap().merge(cartographer.getInternalMap());
                }
            }
        }
    }
}