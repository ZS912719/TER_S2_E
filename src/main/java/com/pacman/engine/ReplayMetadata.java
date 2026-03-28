package com.pacman.engine;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.util.Map;

@Value
@Builder
@Jacksonized
public class ReplayMetadata {
    String mazeFile;
    int ghostCount;
    Map<String, String> ghostAIs;
}
