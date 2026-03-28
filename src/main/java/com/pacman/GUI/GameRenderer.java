package com.pacman.GUI;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.TimeUtils;
import com.pacman.engine.*;

public class GameRenderer extends ApplicationAdapter {
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private float stateTime;

    private AssetManager assets;
    private WorldRenderer mapRenderer;
    private ItemRenderer itemRenderer;
    private ActorRenderer actorRenderer;

    private Texture[] wallTextures;
    private Texture coinTexture;
    private Texture bigCoinTexture;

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
    public void create(){
        batch = new SpriteBatch();
        camera = new OrthographicCamera();

        assets = new AssetManager();
        mapRenderer = new WorldRenderer(mazeMap, assets);
        itemRenderer = new ItemRenderer(gameState, mazeMap, assets);
        actorRenderer = new ActorRenderer(assets, mazeMap);

        setupCamera();
        stateTime = 0f;
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;

        controller.update(delta);
        gameEngine.update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        mapRenderer.render(batch);
        itemRenderer.render(batch);
        actorRenderer.renderPacman(batch, gameState.getPacman(), controller.getMoveCooldown(), stateTime);
        actorRenderer.renderGhosts(batch, gameState, gameEngine.getGhostMoveCooldown(), stateTime);
        batch.end();
    }


    private void setupCamera(){
        float width = mazeMap.getWidth() * 32f;
        float height = mazeMap.getHeight() * 32f;
        camera.setToOrtho(false, width, height);
        camera.update();
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        assets.dispose();
    }
}