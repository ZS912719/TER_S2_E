package com.pacman.GUI.ui;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.pacman.engine.GameEngine;

public class GameOverMenu {
    private final Table table;
    private final GameEngine engine;

    public GameOverMenu(Stage stage, Skin skin, GameEngine engine) {
        this.engine = engine;
        this.table = new Table();
        table.setFillParent(true);
        table.setVisible(false);
        stage.addActor(table);

        Label titleLabel = new Label("Game Over", skin);
        titleLabel.setFontScale(2.0f);
        table.add(titleLabel).padBottom(40).row();

        TextButton playAgainButton = new TextButton("Play Again", skin);
        playAgainButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                try {
                    engine.startNewCustomGame(engine.getLastGhostConfig(), engine.getLastWidth(), engine.getLastHeight());
                    toggle();
                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                }
            }
        });
        table.add(playAgainButton).width(300).height(60);
    }

    public void toggle() {
        table.setVisible(!table.isVisible());
    }

    public boolean isVisible() {
        return table.isVisible();
    }
}
