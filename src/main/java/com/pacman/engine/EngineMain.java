package com.pacman.engine;

import com.pacman.generator.MazeGenerator;

import java.util.List;
/*
public class EngineMain {

    public static void main(String[] args) {
        MazeGenerator generator = new MazeGenerator(14, 15);
        MazeMap map = MazeMap.fromGenerator(generator);

        int startNode = findFirstValidNode(map);
        Pacman pacman = new Pacman(startNode, Direction.RIGHT);

        GameState state = new GameState(map, pacman, List.of());
        GameEngine engine = new GameEngine(state);

        System.out.println("=== Engine test ===");
        printPacmanPosition(state);

        testMove(engine, state, Direction.RIGHT);
        testMove(engine, state, Direction.RIGHT);
        testMove(engine, state, Direction.DOWN);
        testMove(engine, state, Direction.LEFT);
        testMove(engine, state, Direction.UP);
    }

    private static int findFirstValidNode(MazeMap map) {
        for (int i = 0; i < map.getWidth() * map.getHeight(); i++) {
            if (map.isValidNode(i)) {
                return i;
            }
        }
        throw new IllegalStateException("No valid node found in navigation graph.");
    }

    private static void testMove(GameEngine engine, GameState state, Direction direction) {
        boolean moved = engine.movePacman(direction);
        System.out.println("Move " + direction + " -> " + (moved ? "SUCCESS" : "BLOCKED"));
        printPacmanPosition(state);
    }

    private static void printPacmanPosition(GameState state) {
        int nodeId = state.getPacman().getNodeId();
        int row = state.getMazeMap().getRow(nodeId);
        int col = state.getMazeMap().getCol(nodeId);

        System.out.println("Pacman at node " + nodeId + " (row=" + row + ", col=" + col + ")");
    }
}
 */