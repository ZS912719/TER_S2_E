package com.pacman.GUI;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;

public class GameRenderer extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture[] wallTextures;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private boolean[][] grid;
    private final float TILE_SIZE = 128f;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();

        wallTextures = new Texture[16];
        for (int i = 0; i < 16; i++) {
            FileHandle file = Gdx.files.local("Ressources/" + i + ".png");
            if (file.exists()) {
                wallTextures[i] = new Texture(file);
            } else {
                System.out.println("Missing texture for bitmask: " + i);
            }
        }

        loadMazeFromMockAPI();


        if (grid != null && grid.length > 0) {
            float mazePixelWidth = grid[0].length * TILE_SIZE;
            float mazePixelHeight = grid.length * TILE_SIZE;

            camera.setToOrtho(false, mazePixelWidth, mazePixelHeight);
            camera.update();
        }
    }

    private int calculateBitmask(int x, int y) {
        int mask = 0;
        if (y > 0 && grid[y - 1][x]) mask += 1;
        if (x < grid[0].length - 1 && grid[y][x + 1]) mask += 2;
        if (y < grid.length - 1 && grid[y + 1][x]) mask += 4;
        if (x > 0 && grid[y][x - 1]) mask += 8;
        return mask;
    }

    private void loadMazeFromMockAPI() {
        com.badlogic.gdx.files.FileHandle file = com.badlogic.gdx.Gdx.files.local("Gallery/pacman_maze.json");

        if (!file.exists()) {
            throw new RuntimeException("JSOn not found!");
        }

        com.badlogic.gdx.utils.JsonReader reader = new com.badlogic.gdx.utils.JsonReader();
        com.badlogic.gdx.utils.JsonValue root = reader.parse(file);

        int width = root.get("size").getInt("width");
        int height = root.get("size").getInt("height");

        grid = new boolean[height][width];

        com.badlogic.gdx.utils.JsonValue nodes = root.get("nodes");
        for (com.badlogic.gdx.utils.JsonValue node : nodes) {
            int x = node.getInt("x");
            int y = node.getInt("y");
            boolean isWall = node.getBoolean("isWall");

            grid[y][x] = isWall;
        }

        System.out.println("Maze loaded: " + width + "x" + height);
    }


    @Override
    public void render() {
        com.badlogic.gdx.Gdx.gl.glClearColor(0, 0, 0, 1);
        com.badlogic.gdx.Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);

        if (grid == null) return;

        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[0].length; x++) {

                if (grid[y][x]) {
                    int mask = calculateBitmask(x, y);
                    Texture currentWall = wallTextures[mask];

                    if (currentWall != null) {
                        float drawX = x * TILE_SIZE;
                        float drawY = (grid.length - 1 - y) * TILE_SIZE;
                        batch.draw(currentWall, drawX, drawY, TILE_SIZE, TILE_SIZE);
                    }
                }
            }
        }


        batch.end();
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
    }
}
