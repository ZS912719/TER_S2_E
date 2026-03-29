// path/to/com/pacman/GUI/ActorRenderer.java
package com.pacman.GUI.components;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.pacman.GUI.assets.AssetManager;
import com.pacman.engine.*;
import com.pacman.engine.entities.Entity;
import com.pacman.engine.entities.Ghost;
import com.pacman.engine.entities.Pacman;
import com.pacman.engine.model.Direction;
import com.pacman.engine.model.MazeMap;

public class ActorRenderer {
    private final AssetManager assets;
    private final MazeMap mazeMap;
    private final float tileSize = 128f;

    public ActorRenderer(AssetManager assets, MazeMap mazeMap) {
        this.assets = assets;
        this.mazeMap = mazeMap;
    }


    public void renderPacman(SpriteBatch batch, Pacman pacman, float cooldown,float interval, float stateTime) {
        float[] coords = getInterpolatedCoords(pacman, interval, cooldown);

        Animation<TextureRegion> anim = pacman.isPowered() ? assets.getPacmanPowered() : assets.getPacmanNormal();
        TextureRegion frame = anim.getKeyFrame(stateTime, true);


        float rotation = 0;
        boolean flipX = false;
        if (pacman.getDirection() != null) {
            switch (pacman.getDirection()) {
                case LEFT  -> flipX = true;
                case UP    -> rotation = 90f;
                case DOWN  -> rotation = 270f;
                default    -> rotation = 0f;
            }
        }

        drawActor(batch, frame, coords[0], coords[1], rotation, flipX);
    }


    public void renderGhosts(SpriteBatch batch, GameState state, float cooldown,float interval, float stateTime) {
        for (Ghost ghost : state.getGhosts()) {
            float[] coords = getInterpolatedCoords(ghost, interval, cooldown);


            Animation<TextureRegion> anim;
            if (state.areGhostsEdible()) {
                anim = assets.getGhostBlue();
            } else {
                anim = switch (ghost.getName()) {
                    case "Blue"  -> assets.getGhostGreen();
                    case "Pink"  -> assets.getGhostBlue();
                    case "Green" -> assets.getGhostPink();
                    default      -> assets.getGhostWhite();
                };
            }

            TextureRegion frame = anim.getKeyFrame(stateTime, true);
            boolean flipX = (ghost.getDirection() == Direction.LEFT);

            drawActor(batch, frame, coords[0], coords[1], 0, flipX);
        }
    }


    private float[] getInterpolatedCoords(Entity entity, float interval, float cooldown) {
        int curRow = mazeMap.getRow(entity.getNodeId());
        int curCol = mazeMap.getCol(entity.getNodeId());
        int prevRow = mazeMap.getRow(entity.getPreviousNodeId());
        int prevCol = mazeMap.getCol(entity.getPreviousNodeId());

        float visualCol, visualRow;

        if (Math.abs(curCol - prevCol) > 1 || Math.abs(curRow - prevRow) > 1) {
            visualCol = curCol;
            visualRow = curRow;
        } else {
            float alpha = 1.0f - (Math.max(0, cooldown) / interval);
            visualCol = prevCol + (curCol - prevCol) * alpha;
            visualRow = prevRow + (curRow - prevRow) * alpha;
        }

        return new float[]{
                visualCol * tileSize + tileSize / 2f,
                (mazeMap.getHeight() - 1 - visualRow) * tileSize + tileSize / 2f
        };
    }


    private void drawActor(SpriteBatch batch, TextureRegion frame, float x, float y, float rotation, boolean flipX) {
        float size = tileSize * 0.9f;
        float half = size / 2f;

        batch.draw(
                frame.getTexture(),
                x - half, y - half,
                half, half,
                size, size,
                1f, 1f,
                rotation,
                frame.getRegionX(), frame.getRegionY(),
                frame.getRegionWidth(), frame.getRegionHeight(),
                flipX,
                false
        );
    }
}