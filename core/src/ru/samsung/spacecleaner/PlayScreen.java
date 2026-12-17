package ru.samsung.spacecleaner;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

import static ru.samsung.spacecleaner.SpaceCleaner.HEIGHT;
import static ru.samsung.spacecleaner.SpaceCleaner.WIDTH;

final class PlayScreen extends CleanerScreen {
    private enum State { RUNNING, PAUSED, LOST }

    private static final float SCALE = WIDTH / GameSession.WIDTH;
    private final Rectangle pause = new Rectangle(636, 1188, 70, 80);
    private final Rectangle home = new Rectangle(145, 413, 190, 70);
    private final Rectangle next = new Rectangle(385, 413, 190, 70);
    private GameSession session;
    private State state;
    private int steeringPointer;
    private float offset;

    PlayScreen(SpaceCleaner game) {
        super(game);
    }

    @Override public void show() {
        newSession();
        listen(new InputAdapter() {
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                if (!locate(x, y)) return false;
                if (state == State.RUNNING) {
                    if (pause.contains(touch)) {
                        pause();
                    } else if (steeringPointer == -1) {
                        steeringPointer = pointer;
                        steer();
                    }
                } else if (home.contains(touch)) {
                    game.showMenu();
                } else if (next.contains(touch)) {
                    if (state == State.LOST) newSession();
                    else state = State.RUNNING;
                }
                return true;
            }

            @Override public boolean touchDragged(int x, int y, int pointer) {
                if (state != State.RUNNING || steeringPointer != pointer) return false;
                locate(x, y);
                steer();
                return true;
            }

            @Override public boolean touchUp(int x, int y, int pointer, int button) {
                if (steeringPointer != pointer) return false;
                steeringPointer = -1;
                return true;
            }

            @Override public boolean touchCancelled(int x, int y, int pointer, int button) {
                return touchUp(x, y, pointer, button);
            }

            @Override public boolean keyDown(int key) {
                if (key != Input.Keys.ESCAPE && key != Input.Keys.BACK && key != Input.Keys.P) return false;
                if (state == State.RUNNING) pause();
                else if (state == State.PAUSED) state = State.RUNNING;
                else game.showMenu();
                return true;
            }
        });
    }

    private void newSession() {
        dispose();
        session = new GameSession();
        state = State.RUNNING;
        steeringPointer = -1;
        offset = 0;
    }

    private void steer() {
        session.steer(touch.x / SCALE, touch.y / SCALE);
    }

    @Override public void pause() {
        if (state == State.RUNNING) state = State.PAUSED;
        steeringPointer = -1;
    }

    @Override public void hide() {
        dispose();
    }

    @Override public void render(float delta) {
        if (state == State.RUNNING) {
            session.update(delta, game.audio);
            offset = session.elapsed * 85f % HEIGHT;
            if (session.lives == 0) {
                game.data.addScore(session.score);
                steeringPointer = -1;
                state = State.LOST;
            }
        }

        beginDrawing();
        background(offset);
        for (GameSession.Entity entity : session.objects) {
            drawEntity(entity, entity.kind == GameSession.Kind.LASER ? art.laser : art.trash);
        }
        drawEntity(session.ship, art.ship);
        drawHud();
        if (state == State.PAUSED) drawPause();
        if (state == State.LOST) drawResults();
        game.batch.end();
    }

    private void drawEntity(GameSession.Entity entity, Texture texture) {
        Vector2 position = entity.body.getPosition();
        float halfWidth = entity.halfWidth * SCALE;
        float halfHeight = halfWidth * texture.getHeight() / texture.getWidth();
        game.batch.draw(texture, position.x * SCALE - halfWidth, position.y * SCALE - halfHeight,
            halfWidth, halfHeight, 2 * halfWidth, 2 * halfHeight, 1, 1, entity.rotation,
            0, 0, texture.getWidth(), texture.getHeight(), false, false);
    }

    private void drawHud() {
        game.batch.draw(art.header, 0, 1180);
        art.text.draw(game.batch, "Score: " + session.score, 40, 1241);
        for (int i = 0; i < session.lives; i++) game.batch.draw(art.life, 448 + 48 * i, 1218);
        game.batch.draw(art.pause, 640, 1192, 61, 71);
    }

    private void drawPause() {
        game.batch.draw(art.blackout, 0, 0);
        centered(art.title, "Pause", 0, 842, WIDTH);
        button("home", home);
        button("continue", next);
    }

    private void drawResults() {
        game.batch.draw(art.blackout, 0, 0);
        centered(art.title, "Top records", 0, 920, WIDTH);
        centered(art.text, "Your score: " + session.score, 0, 829, WIDTH);
        List<Integer> records = game.data.records();
        for (int i = 0; i < records.size(); i++) {
            centered(art.text, (i + 1) + ".   " + records.get(i), 0, 755 - i * 48, WIDTH);
        }
        button("home", home);
        button("retry", next);
    }

    @Override public void dispose() {
        if (session != null) {
            session.dispose();
            session = null;
        }
    }
}
