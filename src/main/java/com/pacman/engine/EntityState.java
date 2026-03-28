package com.pacman.engine;

import lombok.Value;
@lombok.Builder
@lombok.extern.jackson.Jacksonized
@Value
public class EntityState {
    int nodeId;
    Direction direction;
}
