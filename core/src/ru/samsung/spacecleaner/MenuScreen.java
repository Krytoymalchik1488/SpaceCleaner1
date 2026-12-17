package ru.samsung.spacecleaner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Rectangle;

import static ru.samsung.spacecleaner.SpaceCleaner.WIDTH;

final class MenuScreen extends CleanerScreen {
    private final Rectangle start = new Rectangle(140, 646, 440, 70);
    private final Rectangle settings = new Rectangle(140, 551, 440, 70);
    private final Rectangle exit = new Rectangle(140, 456, 440, 70);

    MenuScreen(SpaceCleaner game) {
        super(game);
    }

    @Override public void show() {
        listen(new InputAdapter() {
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                if (!locate(x, y)) return false;
                if (start.contains(touch)) game.startGame();
                else if (settings.contains(touch)) game.showSettings();
                else if (exit.contains(touch)) Gdx.app.exit();
                else return false;
                return true;
            }

            @Override public boolean keyDown(int key) {
                if (key == Input.Keys.ENTER) game.startGame();
                else if (key == Input.Keys.ESCAPE || key == Input.Keys.BACK) Gdx.app.exit();
                else return false;
                return true;
            }
        });
    }

    @Override public void render(float delta) {
        beginDrawing();
        background(0);
        centered(art.title, "Space Cleaner", 0, 960, WIDTH);
        button("start", start);
        button("settings", settings);
        button("exit", exit);
        game.batch.end();
    }
}
