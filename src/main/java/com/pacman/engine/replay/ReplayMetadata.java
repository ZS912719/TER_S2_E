package com.pacman.engine.replay;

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
    String mazeFile;
    int ghostCount;
    Map<String, String> ghostAIs;
}
