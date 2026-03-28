// path/to/com/pacman/GUI/WorldRenderer.java
package com.pacman.GUI;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.pacman.engine.MazeMap;

public class WorldRenderer {
    private final MazeMap mazeMap;
    private final AssetManager assets;
    private final boolean[][] wallGrid;
    private final float tileSize = 32f;

    public WorldRenderer(MazeMap mazeMap, AssetManager assets) {
        this.mazeMap = mazeMap;
        this.assets = assets;
        this.wallGrid = buildWallGrid();
    }


    public void render(SpriteBatch batch) {
        Texture[] wallTextures = assets.getWallTextures();

        for (int y = 0; y < wallGrid.length; y++) {
            for (int x = 0; x < wallGrid[0].length; x++) {
                if (wallGrid[y][x]) {
                    int mask = calculateBitmask(x, y);
                    Texture currentWall = wallTextures[mask];

                    if (currentWall != null) {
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