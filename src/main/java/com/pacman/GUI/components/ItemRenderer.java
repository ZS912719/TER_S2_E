package com.pacman.GUI.components;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.TimeUtils;
import com.pacman.GUI.assets.AssetManager;
import com.pacman.engine.GameState;
import com.pacman.engine.model.MazeMap;

public class ItemRenderer {
    private final GameState gameState;
    private final MazeMap mazeMap;
    private final AssetManager assets;
    private final float tileSize = 128f;

    public ItemRenderer(GameState gameState, MazeMap mazeMap, AssetManager assets) {
        this.gameState = gameState;
        this.mazeMap = mazeMap;
        this.assets = assets;
    }


    public void render(SpriteBatch batch) {
        drawSmallCoins(batch);
        drawBigCoins(batch);
    }

    private void drawSmallCoins(SpriteBatch batch) {
        Texture texture = assets.getCoinTexture();
        float size = tileSize * 0.4f;

        for (Integer nodeId : gameState.getCoins()) {
            drawTextureAtNode(batch, texture, nodeId, size);
        }
    }

    private void drawBigCoins(SpriteBatch batch) {
        Texture texture = assets.getBigCoinTexture();

        float pulse = (float) Math.sin(TimeUtils.nanoTime() * 0.000000005) * 2f;
        float size = tileSize * 0.7f + pulse;

        for (Integer nodeId : gameState.getBigCoins()) {
            drawTextureAtNode(batch, texture, nodeId, size);
        }
    }


    private void drawTextureAtNode(SpriteBatch batch, Texture texture, int nodeId, float size) {
        int row = mazeMap.getRow(nodeId);
        int col = mazeMap.getCol(nodeId);

        float centerX = col * tileSize + tileSize / 2f;
        float centerY = (mazeMap.getHeight() - 1 - row) * tileSize + tileSize / 2f;

        float half = size / 2f;

        batch.draw(texture,
                centerX - half,
                centerY - half,
                size,
                size);
    }
}