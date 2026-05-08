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
import com.pacman.GUI.ui.ReplayMenu;
import com.pacman.engine.*;
import com.pacman.engine.ai.ghost.AiRegistry;
import com.pacman.engine.ai.pacman.PacmanAiRegistryThomas;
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

    private final MazeMap mazeMap;
    private final GameState gameState;
    private final GameEngine gameEngine;
    private final GameController controller;
    private final ReplayRepository replayRepository;
    private com.badlogic.gdx.graphics.glutils.ShapeRenderer shapeRenderer;
    private final AiRegistry aiRegistry;
    private final PacmanAiRegistryThomas pacmanAiRegistry;


    private Stage uiStage;

    public GameRenderer(MazeMap mazeMap, GameState gameState, GameEngine gameEngine, GameController controller, ReplayRepository repo, AiRegistry aiRegistry, PacmanAiRegistryThomas pacmanAiRegistry) {
        this.mazeMap = mazeMap;
        this.gameState = gameState;
        this.gameEngine = gameEngine;
        this.controller = controller;
        this.replayRepository=repo;
        this.aiRegistry = aiRegistry;
        this.pacmanAiRegistry = pacmanAiRegistry;
    }

    @Override
    public void create(){
        batch = new SpriteBatch();
        camera = new OrthographicCamera();

        uiStage = new Stage(new ScreenViewport());
        Skin skin = new Skin(Gdx.files.internal("assets/ui/uiskin.json"));

        ReplayMenu replayMenu = new ReplayMenu(uiStage, skin, gameEngine, replayRepository, aiRegistry, pacmanAiRegistry, controller);
        controller.setReplayMenu(replayMenu);
        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(uiStage);
        multiplexer.addProcessor(controller);
        Gdx.input.setInputProcessor(multiplexer);

        assets = new AssetManager();
        mapRenderer = new WorldRenderer(mazeMap, assets);
        itemRenderer = new ItemRenderer(gameState, mazeMap, assets);
        actorRenderer = new ActorRenderer(assets, mazeMap);
        shapeRenderer = new com.badlogic.gdx.graphics.glutils.ShapeRenderer();

        setupCamera();
        stateTime = 0f;
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;

       if(!gameEngine.isGameOver()){
           controller.update(delta);
           gameEngine.update(delta);
       }

        mapRenderer.updateMaze(gameState.getMazeMap());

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
        uiStage.act();
        uiStage.draw();

    }


    private void setupCamera(){
        float width = mazeMap.getWidth() * 128f;
        float height = mazeMap.getHeight() * 128f;
        camera.setToOrtho(false, width, height);
        camera.update();
    }

    private void drawReplayOverlay() {
        com.badlogic.gdx.Gdx.gl.glLineWidth(10f);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(com.badlogic.gdx.graphics.Color.RED);

        float margin = 5f;
        shapeRenderer.rect(margin, margin,
                mazeMap.getWidth() * 128f - margin * 2,
                mazeMap.getHeight() * 128f - margin * 2);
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
        batch.begin();

        if (gameEngine.isComparativeMode()) {
            assets.getFont().draw(batch, "Steps: " + gameEngine.getComparisonSteps(), 20, Gdx.graphics.getHeight() - 20);
            if (gameEngine.isComparisonGameOver()) {
                drawComparisonResult(batch);
            }
        } else {
            assets.getFont().draw(batch, "Score: " + gameState.getCollectedCoinsCount(), 20, Gdx.graphics.getHeight() - 20);
            assets.getFont().draw(batch, "Lives: " + gameState.getLives(), 20, Gdx.graphics.getHeight() - 40);
            if (gameEngine.isGameOver()) {
                drawGameOverScreen(batch);
            }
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

    private void drawGameOverScreen(SpriteBatch batch) {
        assets.getFont().getData().setScale(3f);
              String message = gameEngine.isWin() ? "YOU WIN!" : "GAME OVER";
                GlyphLayout layout = new GlyphLayout(assets.getFont(), message);
                assets.getFont().draw(batch, layout, Gdx.graphics.getWidth() / 2f - layout.width / 2, Gdx.graphics.getHeight() / 2f);
                assets.getFont().getData().setScale(1f);
            }
}