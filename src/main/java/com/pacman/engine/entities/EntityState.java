package com.pacman.engine.entities;

import com.pacman.engine.model.Direction;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
@lombok.Builder
@lombok.extern.jackson.Jacksonized
@Value
@AllArgsConstructor(access = AccessLevel.PUBLIC)
public class EntityState {
    int nodeId;
    Direction direction;
}
