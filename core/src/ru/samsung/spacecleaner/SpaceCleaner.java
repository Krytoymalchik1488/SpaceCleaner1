package ru.samsung.spacecleaner;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.utils.viewport.FitViewport;

public final class SpaceCleaner extends Game {
    static final int WIDTH = 720;
    static final int HEIGHT = 1280;
    final FitViewport viewport = new FitViewport(WIDTH, HEIGHT);
    SpriteBatch batch;
    Artwork art;
    Audio audio;
    PlayerData data;
    private MenuScreen menu;
    private SettingsScreen settings;
    private PlayScreen play;

    @Override public void create() {
        Box2D.init();
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
        batch = new SpriteBatch();
        art = new Artwork();
        data = new PlayerData();
        audio = new Audio(data);
        menu = new MenuScreen(this);
        settings = new SettingsScreen(this);
        play = new PlayScreen(this);
        showMenu();
    }

    void showMenu() {
        setScreen(menu);
    }

    void showSettings() {
        setScreen(settings);
    }

    void startGame() {
        setScreen(play);
    }

    @Override public void pause() {
        super.pause();
        audio.pause();
    }

    @Override public void resume() {
        super.resume();
        audio.resume();
    }

    @Override public void dispose() {
        super.dispose();
        play.dispose();
        audio.dispose();
        art.dispose();
        batch.dispose();
    }
}
