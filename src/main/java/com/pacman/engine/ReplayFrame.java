package com.pacman.engine;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Value
@Builder
@Jacksonized
public class ReplayFrame {
    EntityState pacman;
    Map<String, EntityState> ghosts;
    boolean pacmanPowered; //If Pacman can eat Ghosts
}
