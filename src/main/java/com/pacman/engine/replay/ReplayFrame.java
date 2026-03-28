package com.pacman.engine.replay;

import com.pacman.engine.entities.EntityState;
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
public class ReplayFrame {
    EntityState pacman;
    Map<String, EntityState> ghosts;
    boolean pacmanPowered; //If Pacman can eat Ghosts
}
