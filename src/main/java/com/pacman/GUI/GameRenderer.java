package com.pacman.GUI;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.TimeUtils;
import com.pacman.engine.*;

public class GameRenderer extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture[] wallTextures;
    private Texture coinTexture;
    private Texture bigCoinTexture;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;

    private boolean[][] wallGrid;
    private final float TILE_SIZE = 32f;
    private Direction heldDirection = null;
    private float moveCooldown = 0f;
    private static final float MOVE_INTERVAL = 0.12f; // vitesse de déplacement
    private final MazeMap mazeMap;
    private final GameState gameState;
    private final GameEngine gameEngine;
    private final GameController controller;


    public GameRenderer(MazeMap mazeMap, GameState gameState, GameEngine gameEngine, GameController controller) {
        this.mazeMap = mazeMap;
        this.gameState = gameState;
        this.gameEngine = gameEngine;
        this.controller = controller;
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();

        coinTexture = new Texture(Gdx.files.local("Ressources/coin.png"));
        bigCoinTexture = new Texture(Gdx.files.local("Ressources/BigCoin.png"));

        wallTextures = new Texture[16];
        for (int i = 0; i < 16; i++) {
            FileHandle file = Gdx.files.local("Ressources/" + i + ".png");
            if (file.exists()) {
                wallTextures[i] = new Texture(file);
            } else {
                System.out.println("Missing texture for bitmask: " + i);
            }
        }

        buildWallGrid();

        if (wallGrid != null && wallGrid.length > 0) {
            float mazePixelWidth = wallGrid[0].length * TILE_SIZE;
            float mazePixelHeight = wallGrid.length * TILE_SIZE;

            camera.setToOrtho(false, mazePixelWidth, mazePixelHeight);
            camera.update();
        }
    }

    private void buildWallGrid() {
        wallGrid = new boolean[mazeMap.getHeight()][mazeMap.getWidth()];

        for (int y = 0; y < mazeMap.getHeight(); y++) {
            for (int x = 0; x < mazeMap.getWidth(); x++) {
                int nodeId = mazeMap.getNodeId(y, x);
                wallGrid[y][x] = !mazeMap.isValidNode(nodeId);
            }
        }
    }

    private int calculateBitmask(int x, int y) {
        int mask = 0;
        if (y > 0 && wallGrid[y - 1][x]) mask += 1;
        if (x < wallGrid[0].length - 1 && wallGrid[y][x + 1]) mask += 2;
        if (y < wallGrid.length - 1 && wallGrid[y + 1][x]) mask += 4;
        if (x > 0 && wallGrid[y][x - 1]) mask += 8;
        return mask;
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        controller.update(delta);
        gameEngine.update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (wallGrid == null) return;

        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        for (int y = 0; y < wallGrid.length; y++) {
            for (int x = 0; x < wallGrid[0].length; x++) {
                if (wallGrid[y][x]) {
                    int mask = calculateBitmask(x, y);
                    Texture currentWall = wallTextures[mask];

                    if (currentWall != null) {
                        float drawX = x * TILE_SIZE;
                        float drawY = (wallGrid.length - 1 - y) * TILE_SIZE;
                        batch.draw(currentWall, drawX, drawY, TILE_SIZE, TILE_SIZE);
                    }
                }
            }
        }

        batch.end();

        drawCoins();
        drawGhosts();
        drawPacman();
    }

    private void drawCoins() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // petits coins
        for (Integer nodeId : gameState.getCoins()) {
            drawTextureAtNode(coinTexture, nodeId, TILE_SIZE * 0.4f);
        }

        // big coins
        float pulse = (float) Math.sin(TimeUtils.nanoTime() * 0.000000005) * 2f;
        float size = TILE_SIZE * 0.7f + pulse;
        for (Integer nodeId : gameState.getBigCoins()) {
            drawTextureAtNode(bigCoinTexture, nodeId, size);
        }

        batch.end();
    }

    private void drawGhosts() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Ghost ghost : gameState.getGhosts()) {
            switch (ghost.getName()) {
                case "Blinky" -> shapeRenderer.setColor(Color.RED);
                case "Pinky" -> shapeRenderer.setColor(Color.PINK);
                case "Inky" -> shapeRenderer.setColor(Color.CYAN);
                case "Clyde" -> shapeRenderer.setColor(Color.ORANGE);
                default -> shapeRenderer.setColor(Color.WHITE);
            }

            drawGhostCircle(ghost.getNodeId(), TILE_SIZE * 0.30f);
        }

        shapeRenderer.end();
    }

    private void drawPacman() {
        int nodeId = gameState.getPacman().getNodeId();
        int row = mazeMap.getRow(nodeId);
        int col = mazeMap.getCol(nodeId);

        float centerX = col * TILE_SIZE + TILE_SIZE / 2f;
        float centerY = (wallGrid.length - 1 - row) * TILE_SIZE + TILE_SIZE / 2f;

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        if (gameState.getPacman().isPowered()) {
            shapeRenderer.setColor(Color.RED);
        } else {
            shapeRenderer.setColor(Color.YELLOW);
        }

        shapeRenderer.circle(centerX, centerY, TILE_SIZE * 0.35f);
        shapeRenderer.end();
    }

    private void drawTextureAtNode(Texture texture, int nodeId, float size) {
        int row = mazeMap.getRow(nodeId);
        int col = mazeMap.getCol(nodeId);

        float centerX = col * TILE_SIZE + TILE_SIZE / 2f;
        float centerY = (wallGrid.length - 1 - row) * TILE_SIZE + TILE_SIZE / 2f;

        float half = size / 2f;

        batch.draw(texture,
                centerX - half,
                centerY - half,
                size,
                size);
    }

    private void drawGhostCircle(int nodeId, float radius) {
        int row = mazeMap.getRow(nodeId);
        int col = mazeMap.getCol(nodeId);

        float centerX = col * TILE_SIZE + TILE_SIZE / 2f;
        float centerY = (wallGrid.length - 1 - row) * TILE_SIZE + TILE_SIZE / 2f;

        shapeRenderer.circle(centerX, centerY, radius);
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();

        if (wallTextures != null) {
            for (Texture tex : wallTextures) {
                if (tex != null) tex.dispose();
            }
        }
        if (coinTexture != null) coinTexture.dispose();
        if (bigCoinTexture != null) bigCoinTexture.dispose();
    }
}