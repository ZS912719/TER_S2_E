package com.pacman.GUI.ui;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.pacman.engine.GameEngine;
import com.pacman.engine.replay.ReplayRepository;

public class ReplayMenu {
    private final Table table;
    private final GameEngine engine;
    private final ReplayRepository repository;
    private final Skin skin;

    public ReplayMenu(Stage stage, Skin skin, GameEngine engine, ReplayRepository repo) {
        this.skin = skin;
        this.engine = engine;
        this.repository = repo;

        this.table = new Table();
        table.setFillParent(true);
        table.setVisible(false);
        stage.addActor(table);

        buildMenu();
    }

    private void buildMenu() {
        table.clear();
        table.setBackground(skin.getDrawable("default-rect"));

        Label title = new Label("GAME MENU", skin);
        table.add(title).pad(20).row();

        TextButton saveBtn = new TextButton("Save Current Game", skin);
        saveBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                try {
                    String name = "Manual_Save_" + System.currentTimeMillis();
                    engine.saveSession(name);
                    System.out.println("Saved: " + name);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });
        table.add(saveBtn).fillX().pad(5).row();


        table.add(new Label("Load Replay:", skin)).padTop(20).row();
        for (String replayName : repository.listAvailableReplays()) {
            TextButton replayBtn = new TextButton(replayName, skin);
            replayBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                    try {
                        engine.startReplay(replayName);
                        toggle();
                    } catch (Exception e) { e.printStackTrace(); }
                }
            });
            table.add(replayBtn).fillX().pad(2);
            table.row();
        }

        TextButton closeBtn = new TextButton("Close Menu", skin);
        closeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                toggle();
            }
        });
        table.add(closeBtn).padTop(20);
    }

    public void toggle() {
        boolean visible = !table.isVisible();
        table.setVisible(visible);
        if (visible) {
            buildMenu();
        }
    }
    public boolean isVisible(){return table.isVisible();}
}
