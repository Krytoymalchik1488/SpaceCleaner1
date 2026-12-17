package ru.samsung.spacecleaner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

final class Artwork implements Disposable {
    private final Array<Texture> textures = new Array<>();
    final Texture background = texture("background");
    final Texture ship = texture("ship");
    final Texture trash = texture("trash");
    final Texture laser = texture("bullet");
    final Texture life = texture("life");
    final Texture pause = texture("pause_icon");
    final Texture panel = texture("blackout_middle");
    final Texture header = texture("blackout_top");
    final Texture blackout = texture("blackout_full");
    final Texture wideButton = texture("button_background_long");
    final Texture shortButton = texture("button_background_short");
    final BitmapFont title;
    final BitmapFont text;
    final BitmapFont button;

    Artwork() {
        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("fonts/Montserrat-Bold.ttf"));
        try {
            title = font(generator, 54, Color.WHITE);
            text = font(generator, 29, Color.WHITE);
            button = font(generator, 25, Color.valueOf("151529"));
        } finally {
            generator.dispose();
        }
    }

    private Texture texture(String name) {
        Texture texture = new Texture("textures/" + name + ".png");
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        textures.add(texture);
        return texture;
    }

    private BitmapFont font(FreeTypeFontGenerator generator, int size, Color color) {
        FreeTypeFontGenerator.FreeTypeFontParameter style =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        style.size = size;
        style.color = color;
        style.minFilter = Texture.TextureFilter.Linear;
        style.magFilter = Texture.TextureFilter.Linear;
        return generator.generateFont(style);
    }

    @Override public void dispose() {
        title.dispose();
        text.dispose();
        button.dispose();
        for (Texture texture : textures) texture.dispose();
    }
}
