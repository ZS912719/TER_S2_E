// path/to/com/pacman/GUI/WorldRenderer.java
package com.pacman.GUI.components;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.pacman.GUI.assets.AssetManager;
import com.pacman.engine.model.MazeMap;

public class WorldRenderer {
    private  MazeMap mazeMap;
    private final AssetManager assets;
    private  boolean[][] wallGrid;

    public WorldRenderer(MazeMap mazeMap, AssetManager assets) {
        this.assets = assets;
        updateMaze(mazeMap);
    }

    public void updateMaze(MazeMap newMaze) {
        this.mazeMap = newMaze;
        this.wallGrid = buildWallGrid();
    }

    public void render(SpriteBatch batch) {
        Texture[] wallTextures = assets.getWallTextures();
        if (wallGrid == null) return;
        for (int y = 0; y < wallGrid.length; y++) {
            for (int x = 0; x < wallGrid[0].length; x++) {
                if (wallGrid[y][x]) {
                    int mask = calculateBitmask(x, y);
                    Texture currentWall = wallTextures[mask];

                    if (currentWall != null) {
                        float tileSize = 128f;
                        float drawX = x * tileSize;
                        float drawY = (wallGrid.length - 1 - y) * tileSize;
                        batch.draw(currentWall, drawX, drawY, tileSize, tileSize);
                    }
                }
            }
        }
    }


    private boolean[][] buildWallGrid() {
        boolean[][] grid = new boolean[mazeMap.getHeight()][mazeMap.getWidth()];
        for (int y = 0; y < mazeMap.getHeight(); y++) {
            for (int x = 0; x < mazeMap.getWidth(); x++) {
                int nodeId = mazeMap.getNodeId(y, x);
                grid[y][x] = !mazeMap.isValidNode(nodeId);
            }
        }
        return grid;
    }

    private int calculateBitmask(int x, int y) {
        int mask = 0;
        if (y > 0 && wallGrid[y - 1][x]) mask += 1;
        if (x < wallGrid[0].length - 1 && wallGrid[y][x + 1]) mask += 2;
        if (y < wallGrid.length - 1 && wallGrid[y + 1][x]) mask += 4;
        if (x > 0 && wallGrid[y][x - 1]) mask += 8;
        return mask;
    }
}