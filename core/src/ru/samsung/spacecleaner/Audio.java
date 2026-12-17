package ru.samsung.spacecleaner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

final class Audio implements Disposable {
    private final Music background = Gdx.audio.newMusic(Gdx.files.internal("sounds/background_music.mp3"));
    private final Sound shot = Gdx.audio.newSound(Gdx.files.internal("sounds/shoot.mp3"));
    private final Sound impact = Gdx.audio.newSound(Gdx.files.internal("sounds/destroy.mp3"));
    private final PlayerData data;

    Audio(PlayerData data) {
        this.data = data;
        background.setLooping(true);
        background.setVolume(.32f);
        resume();
    }

    void resume() {
        if (data.music()) background.play();
        else background.pause();
    }

    void pause() {
        background.pause();
        shot.stop();
        impact.stop();
    }

    void fire() {
        if (data.sound()) shot.play(.20f);
    }

    void destroy() {
        if (data.sound()) impact.play(.45f);
    }

    @Override public void dispose() {
        background.dispose();
        shot.dispose();
        impact.dispose();
    }
}
