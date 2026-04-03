package com.pacman.GUI.assets;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class AssetManager {
    @Getter private Texture coinTexture;
    @Getter private Texture bigCoinTexture;
    @Getter private Texture[] wallTextures;
    @Getter
    private final BitmapFont font;

    @Getter private Animation<TextureRegion> pacmanNormal;
    @Getter private Animation<TextureRegion> pacmanPowered;

    @Getter private Animation<TextureRegion> ghostBlue;
    @Getter private Animation<TextureRegion> ghostPink;
    @Getter private Animation<TextureRegion> ghostGreen;
    @Getter private Animation<TextureRegion> ghostWhite;

    private final List<Texture> allTextures = new ArrayList<>();

    public AssetManager() {
        loadAssets();
        this.font = new BitmapFont();
    }

    private void loadAssets() {
        coinTexture = loadAndTrack("Ressources/coin.png");
        bigCoinTexture = loadAndTrack("Ressources/BigCoin.png");

        wallTextures = new Texture[16];
        for (int i = 0; i < 16; i++) {
            String path = "Ressources/" + i + ".png";
            if (Gdx.files.local(path).exists()) {
                wallTextures[i] = loadAndTrack(path);
            }
        }

        pacmanNormal = loadAnimation("Pacman", 4, 0.08f, Animation.PlayMode.LOOP_PINGPONG);
        pacmanPowered = loadAnimation("PacmanRed", 4, 0.08f, Animation.PlayMode.LOOP_PINGPONG);

        float ghostSpeed = 0.5f;
        ghostBlue = loadAnimation("GhostBlue", 2, ghostSpeed, Animation.PlayMode.LOOP);
        ghostPink = loadAnimation("GhostPink", 2, ghostSpeed, Animation.PlayMode.LOOP);
        ghostGreen = loadAnimation("GhostGreen", 2, ghostSpeed, Animation.PlayMode.LOOP);
        ghostWhite = loadAnimation("GhostWhite", 2, ghostSpeed, Animation.PlayMode.LOOP);
    }


    private Texture loadAndTrack(String path) {
        Texture tex = new Texture(Gdx.files.local(path));
        allTextures.add(tex);
        return tex;
    }


    private Animation<TextureRegion> loadAnimation(String prefix, int frames, float duration, Animation.PlayMode mode) {
        TextureRegion[] regions = new TextureRegion[frames];
        for (int i = 0; i < frames; i++) {
            regions[i] = new TextureRegion(loadAndTrack("Ressources/" + prefix + (i + 1) + ".png"));
        }
        Animation<TextureRegion> anim = new Animation<>(duration, regions);
        anim.setPlayMode(mode);
        return anim;
    }


    public void dispose() {
        for (Texture tex : allTextures) {
            if (tex != null) tex.dispose();
        }
        if (font != null) font.dispose();
    }
}