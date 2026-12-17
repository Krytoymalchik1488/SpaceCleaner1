package ru.samsung.spacecleaner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;

import static ru.samsung.spacecleaner.SpaceCleaner.HEIGHT;
import static ru.samsung.spacecleaner.SpaceCleaner.WIDTH;

abstract class CleanerScreen extends ScreenAdapter {
    final SpaceCleaner game;
    final Artwork art;
    final Vector2 touch = new Vector2();

    CleanerScreen(SpaceCleaner game) {
        this.game = game;
        this.art = game.art;
    }

    void listen(InputAdapter input) {
        Gdx.input.setInputProcessor(input);
    }

    boolean locate(int screenX, int screenY) {
        game.viewport.unproject(touch.set(screenX, screenY));
        return touch.x >= 0 && touch.x <= WIDTH && touch.y >= 0 && touch.y <= HEIGHT;
    }

    @Override public void resize(int width, int height) {
        game.viewport.update(width, height, true);
    }

    void beginDrawing() {
        ScreenUtils.clear(.02f, .02f, .06f, 1f);
        game.viewport.apply();
        game.batch.setProjectionMatrix(game.viewport.getCamera().combined);
        game.batch.begin();
    }

    void background(float offset) {
        game.batch.draw(art.background, 0, -offset, WIDTH, HEIGHT);
        if (offset > 0) game.batch.draw(art.background, 0, HEIGHT - offset, WIDTH, HEIGHT);
    }

    void centered(BitmapFont font, String text, float x, float top, float width) {
        font.draw(game.batch, text, x, top, width, Align.center, false);
    }

    void button(String text, Rectangle bounds) {
        Texture texture = bounds.width > 240 ? art.wideButton : art.shortButton;
        game.batch.draw(texture, bounds.x, bounds.y, bounds.width, bounds.height);
        float textTop = bounds.y + (bounds.height + art.button.getCapHeight()) / 2f;
        centered(art.button, text, bounds.x, textTop, bounds.width);
    }
}
