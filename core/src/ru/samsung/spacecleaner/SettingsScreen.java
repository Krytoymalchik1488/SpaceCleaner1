package ru.samsung.spacecleaner;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Rectangle;

import static ru.samsung.spacecleaner.SpaceCleaner.WIDTH;

final class SettingsScreen extends CleanerScreen {
    private final Rectangle music = new Rectangle(130, 696, 460, 66);
    private final Rectangle sound = new Rectangle(130, 624, 460, 66);
    private final Rectangle clear = new Rectangle(130, 552, 460, 66);
    private final Rectangle back = new Rectangle(280, 447, 160, 70);
    private boolean cleared;

    SettingsScreen(SpaceCleaner game) {
        super(game);
    }

    @Override public void show() {
        cleared = false;
        listen(new InputAdapter() {
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                if (!locate(x, y)) return false;
                if (back.contains(touch)) {
                    game.showMenu();
                } else if (music.contains(touch)) {
                    game.data.toggleMusic();
                    game.audio.resume();
                } else if (sound.contains(touch)) {
                    game.data.toggleSound();
                } else if (clear.contains(touch)) {
                    game.data.clearRecords();
                    cleared = true;
                } else {
                    return false;
                }
                return true;
            }

            @Override public boolean keyDown(int key) {
                if (key != Input.Keys.ESCAPE && key != Input.Keys.BACK) return false;
                game.showMenu();
                return true;
            }
        });
    }

    @Override public void render(float delta) {
        beginDrawing();
        background(0);
        centered(art.title, "Settings", 0, 956, WIDTH);
        game.batch.draw(art.panel, 85, 365);
        row(music, "music: " + (game.data.music() ? "ON" : "OFF"));
        row(sound, "sound: " + (game.data.sound() ? "ON" : "OFF"));
        row(clear, cleared ? "records cleared" : "clear records");
        button("return", back);
        game.batch.end();
    }

    private void row(Rectangle bounds, String label) {
        centered(art.text, label, bounds.x,
            bounds.y + (bounds.height + art.text.getCapHeight()) / 2f, bounds.width);
    }
}
