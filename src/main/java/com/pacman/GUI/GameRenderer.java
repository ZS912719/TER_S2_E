package com.pacman.GUI;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.pacman.GUI.assets.AssetManager;
import com.pacman.GUI.components.ActorRenderer;
import com.pacman.GUI.components.ItemRenderer;
import com.pacman.GUI.components.WorldRenderer;
import com.pacman.GUI.ui.GameOverMenu;
import com.pacman.GUI.ui.ReplayMenu;
import com.pacman.engine.*;
import com.pacman.engine.ai.core.AiRegistry;
import com.pacman.engine.ai.pacman.PacmanAIRegistry;
import com.pacman.engine.handlers.GameController;
import com.pacman.engine.model.MazeMap;
import com.pacman.engine.replay.ReplayRepository;

public class GameRenderer extends ApplicationAdapter {
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private float stateTime;

    private AssetManager assets;
    private WorldRenderer mapRenderer;
    private ItemRenderer itemRenderer;
    private ActorRenderer actorRenderer;

    private final GameState gameState;
    private final GameEngine gameEngine;
    private final GameController controller;
    private final ReplayRepository replayRepository;
    private com.badlogic.gdx.graphics.glutils.ShapeRenderer shapeRenderer;
    private final AiRegistry aiRegistry;
    private final PacmanAIRegistry pacmanAIRegistry;

    private MazeMap lastMazeMap;
    private Stage uiStage;
    private GameOverMenu gameOverMenu;
    private ReplayMenu replayMenu;

    private int lastMazeWidth = 0;
    private int lastMazeHeight = 0;

    public GameRenderer(MazeMap mazeMap, GameState gameState, GameEngine gameEngine, GameController controller, ReplayRepository repo, AiRegistry aiRegistry, PacmanAIRegistry pacmanAIRegistry) {
        this.gameState = gameState;
        this.gameEngine = gameEngine;
        this.controller = controller;
        this.replayRepository=repo;
        this.aiRegistry = aiRegistry;
        this.pacmanAIRegistry = pacmanAIRegistry;
    }

    @Override
    public void create(){
        batch = new SpriteBatch();
        camera = new OrthographicCamera();

        uiStage = new Stage(new ScreenViewport());
        Skin skin = new Skin(Gdx.files.internal("assets/ui/uiskin.json"));

        replayMenu = new ReplayMenu(uiStage, skin, gameEngine, replayRepository, aiRegistry, pacmanAIRegistry, controller);
        gameOverMenu = new GameOverMenu(uiStage, skin, gameEngine);
        controller.setReplayMenu(replayMenu);
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(uiStage);
        multiplexer.addProcessor(controller);
        Gdx.input.setInputProcessor(multiplexer);

        assets = new AssetManager();
        mapRenderer = new WorldRenderer(gameState.getMazeMap(), assets);
        itemRenderer = new ItemRenderer(gameState, gameState.getMazeMap(), assets);
        actorRenderer = new ActorRenderer(assets, gameState.getMazeMap());
        shapeRenderer = new com.badlogic.gdx.graphics.glutils.ShapeRenderer();

        stateTime = 0f;
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;

        handleMazeAndCameraUpdate();

        boolean isPaused = replayMenu.isVisible() || gameOverMenu.isVisible();

        if (!isPaused) {
            if (gameEngine.isGameOver()) {
                gameOverMenu.toggle();
            } else {
                controller.update(delta);
                gameEngine.update(delta);
            }
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        mapRenderer.render(batch);
        itemRenderer.render(batch);
        float currentInterval = gameEngine.getPacmanMoveInterval();
        actorRenderer.renderPacman(batch, gameState.getPacman(), controller.getMoveCooldown(),currentInterval, stateTime);
        actorRenderer.renderGhosts(batch, gameState, gameEngine.getGhostMoveCooldown(),gameEngine.getGhostMoveInterval(),stateTime);
        batch.end();

        drawHud();
        uiStage.act(delta);
        uiStage.draw();

    }

    private void handleMazeAndCameraUpdate() {
        MazeMap currentMaze = gameState.getMazeMap();

        if (currentMaze != lastMazeMap || currentMaze.getWidth() != lastMazeWidth || currentMaze.getHeight() != lastMazeHeight) {
            lastMazeMap = currentMaze;
            lastMazeWidth = currentMaze.getWidth();
            lastMazeHeight = currentMaze.getHeight();

            setupCamera(currentMaze);

            mapRenderer = new WorldRenderer(currentMaze, assets);
            itemRenderer = new ItemRenderer(gameState, currentMaze, assets);
            actorRenderer = new ActorRenderer(assets, currentMaze);

            uiStage.setKeyboardFocus(null);
        }
    }


    private void setupCamera(MazeMap mazeMap) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float worldWidth = mazeMap.getWidth() * 128f;
        float worldHeight = mazeMap.getHeight() * 128f;

        float screenAspect = screenWidth / screenHeight;
        float worldAspect = worldWidth / worldHeight;

        float viewportWidth;
        float viewportHeight;

        if (screenAspect >= worldAspect) {
            // fit height
            viewportHeight = worldHeight;
            viewportWidth = worldHeight * screenAspect;
        } else {
            // fit width
            viewportWidth = worldWidth;
            viewportHeight = worldWidth / screenAspect;
        }

        camera.setToOrtho(false, viewportWidth, viewportHeight);

        // center camera
        camera.position.set(worldWidth / 2f, worldHeight / 2f, 0);
        camera.update();
    }

    private void drawReplayOverlay() {
        com.badlogic.gdx.Gdx.gl.glLineWidth(10f);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(com.badlogic.gdx.graphics.Color.RED);

        float margin = 5f;
        shapeRenderer.rect(margin, margin,
                gameState.getMazeMap().getWidth() * 128f - margin * 2,
                gameState.getMazeMap().getHeight() * 128f - margin * 2);
        shapeRenderer.end();
        com.badlogic.gdx.Gdx.gl.glLineWidth(1f);
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        assets.dispose();
    }

    private void drawHud() {
        batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.begin();
        if (gameEngine.isComparativeMode()) {
            assets.getFont().draw(batch, "Steps: " + gameEngine.getComparisonSteps(), 20, Gdx.graphics.getHeight() - 20);
            if (gameEngine.isComparisonGameOver()) {
                drawComparisonResult(batch);
            }
        } else {
            assets.getFont().draw(batch, "Score: " + gameState.getCollectedCoinsCount(), 20, Gdx.graphics.getHeight() - 20);
            assets.getFont().draw(batch, "Lives: " + gameState.getLives(), 20, Gdx.graphics.getHeight() - 40);
        }
        batch.end();
        if (gameEngine.isReplaying()) {
            drawReplayOverlay();
        }
    }

    private void drawComparisonResult(SpriteBatch batch) {
        assets.getFont().getData().setScale(2f);
               assets.getFont().draw(batch, "CAPTURED AFTER " + gameEngine.getComparisonSteps() + " STEPS",
                       100, Gdx.graphics.getHeight() / 2f);
               assets.getFont().getData().setScale(1f);
    }

    @Override
    public void resize(int width, int height) {
        uiStage.getViewport().update(width, height, true);

        if (gameState != null && gameState.getMazeMap() != null) {
            setupCamera(gameState.getMazeMap());
        }
    }
}
