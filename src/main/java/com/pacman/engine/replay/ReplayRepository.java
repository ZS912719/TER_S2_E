package com.pacman.engine.replay;

import com.pacman.engine.model.MazeMap;

import java.io.IOException;
import java.util.List;

public interface ReplayRepository {
    void save(String id, ReplaySession session) throws IOException;
    ReplaySession load(String id) throws IOException;
    List<String> listAvailableReplays();
    MazeMap loadMaze(long seed, int width, int height) throws IOException;
}
