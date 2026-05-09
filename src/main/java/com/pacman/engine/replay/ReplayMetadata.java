package com.pacman.engine.replay;

import com.pacman.engine.ai.core.GhostAIType;
import com.pacman.engine.handlers.APIHandler;
import com.pacman.engine.model.MazeMap;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Value
@Builder
@Jacksonized
@AllArgsConstructor(access = AccessLevel.PUBLIC)
public class ReplayMetadata {
    int ghostCount;
    int width,height;
    long seed;
    Map<String, GhostAIType> ghostAIs;

    public MazeMap getMazeFile(){
        APIHandler apih= new APIHandler();
        return apih.getMaze(width,height,seed);
    }
}
