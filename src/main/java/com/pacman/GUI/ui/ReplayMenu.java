// path/to/com/pacman/gui/ui/ReplayMenu.java
package com.pacman.GUI.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.pacman.engine.GameEngine;
import com.pacman.engine.ai.core.AiRegistry;
import com.pacman.engine.ai.pacman.PacmanAI;
import com.pacman.engine.ai.pacman.PacmanAIRegistry;
import com.pacman.engine.handlers.GameController;
import com.pacman.engine.model.GhostConfig;
import com.pacman.engine.replay.ReplayRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ReplayMenu {
    private final Table table;
    private final GameEngine engine;
    private final ReplayRepository repository;
    private final AiRegistry aiRegistry;
    private final Skin skin;
    private final PacmanAIRegistry pacmanAIRegistry;
    private final GameController controller;
    private String selectedReplayForComparison;

    public ReplayMenu(Stage stage, Skin skin, GameEngine engine, ReplayRepository repo, AiRegistry aiReg, PacmanAIRegistry pacmanAIRegistry, GameController controller) {
        this.skin = skin;
        this.engine = engine;
        this.repository = repo;
        this.aiRegistry = aiReg;
        this.pacmanAIRegistry = pacmanAIRegistry;
        this.controller = controller;

        this.table = new Table();
        table.setFillParent(true);
        table.setVisible(false);
        stage.addActor(table);

        showMainMenu();
    }


    private void showMainMenu() {
        table.clear();
        table.setBackground(skin.getDrawable("bg-blue"));
        table.defaults().pad(10).fillX().width(300);

        Label titleLabel = new Label("Main Menu", skin);
        titleLabel.setFontScale(1.5f);
        table.add(titleLabel).pad(20).row();

        TextButton customGameBtn = new TextButton("New Custom Game", skin);
        customGameBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                showCustomGameMenu();
            }
        });
        table.add(customGameBtn).row();

        TextButton replayMgmtBtn = new TextButton("Replay Management", skin);
        replayMgmtBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                showReplayManagementMenu();
            }
        });
        table.add(replayMgmtBtn).row();

        TextButton compModeBtn = new TextButton("AI-Comparison", skin);
        compModeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                showComparisonReplaySelection();
            }
        });
        table.add(compModeBtn).row();

        TextButton saveBtn = new TextButton("Save Current Game", skin);
        saveBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                try {
                    String name = "Save_" + System.currentTimeMillis();
                    engine.saveSession(name);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });
        table.add(saveBtn).row();

        TextButton closeBtn = new TextButton("Back to Game", skin);
        closeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                toggle();
            }
        });
        table.add(closeBtn).padTop(30);
    }

    private void showCustomGameMenu() {
        table.clear();
        table.defaults().pad(5).fillX();

        table.add(new Label("CUSTOM GAME SETUP", skin)).colspan(2).pad(20).row();

        final Label errorLabel = new Label("", skin);
        errorLabel.setColor(Color.RED);
        table.add(errorLabel).colspan(2).row();

        table.add(new Label("Maze Width:", skin));
        final TextField widthField = new TextField("29", skin);
        table.add(widthField).row();

        table.add(new Label("Maze Height:", skin));
        final TextField heightField = new TextField("31", skin);
        table.add(heightField).row();

        table.add(new Label("Pac-Man AI:",skin));
        final SelectBox<String> pacmanAiSelect = new SelectBox<>(skin);
        List<String> pacmanAIs = Stream.concat(Stream.of("Human"), pacmanAIRegistry.getAvailableAIs().stream()).collect(Collectors.toList());
        pacmanAiSelect.setItems(pacmanAIs.toArray(new String[0]));
        table.add(pacmanAiSelect).row();


        table.add(new Label("Number Ghosts:", skin));
        final SelectBox<Integer> countSelect = new SelectBox<>(skin);
        countSelect.setItems(0,1, 2, 3, 4);
        table.add(countSelect).row();


        final Table aiFieldsTable = new Table();
        table.add(aiFieldsTable).colspan(2).row();

        Runnable rebuildAiRows = () -> {
            aiFieldsTable.clear();

            for (int i = 0; i < countSelect.getSelected(); i++) {
                aiFieldsTable.add(new Label("Ghost " + (i + 1) + " AI:", skin)).padRight(10);

                SelectBox<String> aiSelect = new SelectBox<>(skin);
                aiSelect.setItems(aiRegistry.getAvailableAIs().toArray(new String[0]));
                aiSelect.setName("ai_select_" + i);

                aiFieldsTable.add(aiSelect).width(150).row();
            }
        };

        rebuildAiRows.run();

        countSelect.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                rebuildAiRows.run();
            }
        });

        TextButton startBtn = new TextButton("START GAME", skin);
        startBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                int width, height;
                try {
                    width = Integer.parseInt(widthField.getText());
                    height = Integer.parseInt(heightField.getText());
                } catch (NumberFormatException e) {
                    errorLabel.setText("Width and Height must be numbers.");
                    return;
                }

                if (width < 17 || height < 17) {
                    errorLabel.setText("Width and Height must be at least 17.");
                    return;
                }
                errorLabel.setText("");

                String selectedPacmanAI = pacmanAiSelect.getSelected();
                if ("Human".equals(selectedPacmanAI)) {
                    controller.setPacmanAI(null);
                } else {
                    PacmanAI pacmanAI = pacmanAIRegistry.createAI(selectedPacmanAI);
                    controller.setPacmanAI(pacmanAI);
                }

                List<GhostConfig> configs = new ArrayList<>();
                String[] colors = {"Blue", "Pink", "Green", "White"};

                for (int i = 0; i < countSelect.getSelected(); i++) {
                    SelectBox<String> sb = aiFieldsTable.findActor("ai_select_" + i);
                    configs.add(new GhostConfig(colors[i], sb.getSelected()));
                }
                try {
                    engine.startNewCustomGame(configs, width, height);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
                toggle();
            }
        });
        table.add(startBtn).colspan(2).padTop(20).row();

        addBackButton();
    }


    private void showReplayManagementMenu() {
        table.clear();
        table.defaults().pad(5).fillX();

        table.add(new Label("REPLAY MANAGEMENT", skin)).colspan(2).pad(20).row();

        table.add(new Label("Available Replays:", skin)).colspan(2).padTop(10).row();
        Table listTable = new Table();
        for (String name : repository.listAvailableReplays()) {
            TextButton btn = new TextButton(name, skin);
            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                    try {
                        engine.startReplay(name);
                        toggle();
                    } catch (Exception e) { e.printStackTrace(); }
                }
            });
            listTable.add(btn).fillX().pad(2).row();
        }

        ScrollPane scroll = new ScrollPane(listTable, skin);
        table.add(scroll).colspan(2).height(200).row();

        addBackButton();
    }

    private void addBackButton() {
        TextButton backBtn = new TextButton("<- Back", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                showMainMenu();
            }
        });
        table.add(backBtn).colspan(2).padTop(20);
    }

    public void toggle() {
        table.setVisible(!table.isVisible());
        if (table.isVisible()) {
            showMainMenu();
        }
    }

    public boolean isVisible() { return table.isVisible(); }

    private void showComparisonReplaySelection() {
        table.clear();
        table.add(new Label("1. Choose Replay", skin)).pad(20).row();

        for (String name : repository.listAvailableReplays()) {
            TextButton btn = new TextButton(name, skin);
            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                    selectedReplayForComparison = name;
                    showComparisonGhostSetup();
                }
            });
            table.add(btn).fillX().pad(2).row();
        }
        addBackButton();
    }

    private void showComparisonGhostSetup() {
        table.clear();
        table.add(new Label("2. Ghost Configurator", skin)).colspan(2).pad(20).row();

        final SelectBox<Integer> countSelect = new SelectBox<>(skin);
        countSelect.setItems(1, 2, 3, 4);
        table.add(new Label("Number:", skin));
        table.add(countSelect).row();

        final Table aiTable = new Table();
        table.add(aiTable).colspan(2).row();

        Runnable updateRows = () -> {
            aiTable.clear();

            for (int i = 0; i < countSelect.getSelected(); i++) {
                SelectBox<String> sb = new SelectBox<>(skin);

                sb.setItems(aiRegistry.getAvailableAIs().toArray(new String[0]));
                sb.setName("comp_ai_" + i);

                aiTable.add(new Label("Ghost " + (i + 1), skin));
                aiTable.add(sb).width(150).row();
            }
        };

        countSelect.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                updateRows.run();
            }
        });

        updateRows.run();

        TextButton runBtn = new TextButton("START SIMULATION", skin);
        runBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                List<GhostConfig> configs = new ArrayList<>();

                for (int i = 0; i < countSelect.getSelected(); i++) {
                    SelectBox<String> sb = aiTable.findActor("comp_ai_" + i);

                    configs.add(new GhostConfig(
                            "Color" + i,
                            sb.getSelected()
                    ));
                }

                try {
                    engine.startComparison(selectedReplayForComparison, configs);
                    toggle();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        table.add(runBtn).colspan(2).padTop(20);
    }
}
