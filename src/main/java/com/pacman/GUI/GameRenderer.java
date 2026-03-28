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
    private Texture[] wallTextures;
    private Texture coinTexture;
    private Texture bigCoinTexture;

    private Animation<TextureRegion> pacmanAnimation;
    private Animation<TextureRegion> pacmanRedAnimation;
    private Animation<TextureRegion> ghostBlueAnimation;
    private Animation<TextureRegion> ghostGreenAnimation;
    private Animation<TextureRegion> ghostPinkAnimation;
    private Animation<TextureRegion> ghostWhiteAnimation;


    private float stateTime;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;

    private boolean[][] wallGrid;
    private final float TILE_SIZE = 32f;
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

        loadWallTexture();
        buildWallGrid();
        setupCamera();

        pacmanAnimation = loadAnimation("Pacman", 4, 0.08f, Animation.PlayMode.LOOP_PINGPONG);
        pacmanRedAnimation = loadAnimation("PacmanRed", 4, 0.08f, Animation.PlayMode.LOOP_PINGPONG);

        float ghostAnimSpeed = 0.5f;
        ghostBlueAnimation  = loadAnimation("GhostBlue", 2, ghostAnimSpeed, Animation.PlayMode.LOOP);
        ghostPinkAnimation  = loadAnimation("GhostPink", 2, ghostAnimSpeed, Animation.PlayMode.LOOP);
        ghostGreenAnimation = loadAnimation("GhostGreen", 2, ghostAnimSpeed, Animation.PlayMode.LOOP);
        ghostWhiteAnimation = loadAnimation("GhostWhite", 2, ghostAnimSpeed, Animation.PlayMode.LOOP);
        stateTime = 0f;
    }

    private Animation<TextureRegion> loadAnimation(String prefix, int frameCount, float frameDuration, Animation.PlayMode mode) {
        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            Texture tex = new Texture(Gdx.files.local("Ressources/" + prefix + (i + 1) + ".png"));
            frames[i] = new TextureRegion(tex);
        }
        Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
        anim.setPlayMode(mode);
        return anim;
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
        stateTime += delta;

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        controller.update(delta);
        gameEngine.update(delta);
        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        renderWalls();
        drawCoins();
        drawPacman();
        drawGhosts();
        batch.end();
    }

    private void renderWalls() {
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
    }

    private void drawCoins() {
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
    }

    private void drawGhosts() {
        for (Ghost ghost : gameState.getGhosts()) {

            float[] coords = getInterpolatedCoords(ghost, GameEngine.getGHOST_MOVE_INTERVAL(), gameEngine.getGhostMoveCooldown());
            float centerX = coords[0];
            float centerY = coords[1];

            Animation<TextureRegion> activeAnim;

            if (gameState.areGhostsEdible()) {

                activeAnim = ghostBlueAnimation;
            } else {

                activeAnim = switch (ghost.getName()) {
                    case "Blue" -> ghostGreenAnimation;
                    case "Green"  -> ghostPinkAnimation;
                    case "Pink"   -> ghostBlueAnimation;
                    case "White"  -> ghostWhiteAnimation;
                    default       -> ghostWhiteAnimation;
                };
            }

            TextureRegion currentFrame = activeAnim.getKeyFrame(stateTime, true);


            float size = TILE_SIZE * 0.85f;
            float half = size / 2f;
            boolean flipX = (ghost.getDirection() == Direction.LEFT);


            batch.draw(
                    currentFrame.getTexture(),
                    centerX - half, centerY - half,
                    half, half,
                    size, size,
                    1f, 1f,
                    0,
                    currentFrame.getRegionX(), currentFrame.getRegionY(),
                    currentFrame.getRegionWidth(), currentFrame.getRegionHeight(),
                    flipX,
                    false
            );
        }
    }

    private void drawPacman() {
        Pacman pacman = gameState.getPacman();

        float[] coords = getInterpolatedCoords(pacman, 0.12f, controller.getMoveCooldown());
        float centerX = coords[0];
        float centerY = coords[1];

        Animation<TextureRegion> activeAnimation = pacman.isPowered()
                ? pacmanRedAnimation
                : pacmanAnimation;

        TextureRegion currentFrame = activeAnimation.getKeyFrame(stateTime, true);
        float size = TILE_SIZE * 0.9f;
        float half = size / 2f;

        float rotation = 0;
        Direction dir = pacman.getDirection();
        boolean flipX = false;
        if (dir != null) {
            switch (dir) {
                case LEFT -> flipX = true;
                case UP ->rotation= 90f;
                case DOWN -> rotation=270f;
                default -> rotation=0f;
            }
        }
        batch.draw(
                currentFrame.getTexture(),
                centerX - half, centerY - half,
                half, half,
                size, size,
                1f, 1f,
                rotation,
                currentFrame.getRegionX(), currentFrame.getRegionY(),
                currentFrame.getRegionWidth(), currentFrame.getRegionHeight(),
                flipX,
                false
        );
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



    private void loadWallTexture(){
        wallTextures = new Texture[16];
        for (int i = 0; i < 16; i++) {
            FileHandle file = Gdx.files.local("Ressources/" + i + ".png");
            if (file.exists()) {
                wallTextures[i] = new Texture(file);
            } else {
                System.out.println("Missing texture for bitmask: " + i);
            }
        }
    }

    private void setupCamera(){
        if (wallGrid != null && wallGrid.length > 0) {
            float mazePixelWidth = wallGrid[0].length * TILE_SIZE;
            float mazePixelHeight = wallGrid.length * TILE_SIZE;

            camera.setToOrtho(false, mazePixelWidth, mazePixelHeight);
            camera.update();
        }
    }

    private float[] getInterpolatedCoords(Entity entity, float moveInterval, float currentCooldown) {
        int curRow = mazeMap.getRow(entity.getNodeId());
        int curCol = mazeMap.getCol(entity.getNodeId());
        int prevRow = mazeMap.getRow(entity.getPreviousNodeId());
        int prevCol = mazeMap.getCol(entity.getPreviousNodeId());

        float visualCol;
        float visualRow;

        if (Math.abs(curCol - prevCol) > 1 || Math.abs(curRow - prevRow) > 1) {
            visualCol = curCol;
            visualRow = curRow;
        } else {
            float alpha = 1.0f - (Math.max(0, currentCooldown) / moveInterval);
            visualCol = prevCol + (curCol - prevCol) * alpha;
            visualRow = prevRow + (curRow - prevRow) * alpha;
        }

        float centerX = visualCol * TILE_SIZE + TILE_SIZE / 2f;
        float centerY = (wallGrid.length - 1 - visualRow) * TILE_SIZE + TILE_SIZE / 2f;

        return new float[]{centerX, centerY};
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