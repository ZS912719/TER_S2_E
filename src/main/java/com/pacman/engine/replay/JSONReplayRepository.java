package com.pacman.engine.replay;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pacman.engine.model.MazeMap;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class JSONReplayRepository implements ReplayRepository {
    private final ObjectMapper mapper = new ObjectMapper();
    private static final String REPLAY_DIR = "replays/";
    private static final String MAZE_DIR = "mazes/";

    public JSONReplayRepository() {
        mapper.findAndRegisterModules();
    }

    @Override
    public void save(String filename, ReplaySession session) throws IOException {
        File file = new File(REPLAY_DIR + filename + ".json");
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, session);
    }

    @Override
    public ReplaySession load(String filename) throws IOException {
        File file = new File(REPLAY_DIR + filename + ".json");
        return mapper.readValue(file, ReplaySession.class);
    }

    @Override
    public List<String> listAvailableReplays() {
        File folder = new File(REPLAY_DIR);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return List.of();

        return java.util.Arrays.stream(files)
                .map(f -> f.getName().replace(".json", ""))
                .toList();
    }

    @Override
    public MazeMap loadMaze(String mazeId) throws IOException {
        String fileName = mazeId.endsWith(".json") ? mazeId : mazeId + ".json";
        File file = new File(MAZE_DIR + fileName);

        if (!file.exists()) {
            throw new IOException("Maze-JSON not found: " + file.getAbsolutePath());
        }

        return mapper.readValue(file, MazeMap.class);
    }

    public void saveMaze(String mazeId, MazeMap mazeMap) throws IOException {
        String fileName = mazeId.endsWith(".json") ? mazeId : mazeId + ".json";
        File file = new File(MAZE_DIR + fileName);
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, mazeMap);
    }
}