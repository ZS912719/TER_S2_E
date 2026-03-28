package com.pacman.engine;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

@Value
@Builder
@Jacksonized
public class ReplaySession {
    ReplayMetadata metadata;
    List<ReplayFrame> frames;
}
