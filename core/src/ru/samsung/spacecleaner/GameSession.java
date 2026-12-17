package ru.samsung.spacecleaner;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Disposable;
import java.util.ArrayList;
import java.util.List;

final class GameSession implements Disposable {
    static final float WIDTH = 9f;
    static final float HEIGHT = 16f;
    private static final float STEP = 1f / 120f;
    private static final float FIRE_INTERVAL = .32f;
    private static final float SHIP_HALF_WIDTH = .48f;
    private static final float SHIP_HALF_HEIGHT = .58f;

    enum Kind { SHIP, TRASH, LASER }

    static final class Entity {
        final Kind kind;
        final Body body;
        final float halfWidth;
        final float spin;
        float rotation;
        boolean removed;

        Entity(Kind kind, Body body, float halfWidth, float spin) {
            this.kind = kind;
            this.body = body;
            this.halfWidth = halfWidth;
            this.spin = spin;
        }
    }

    private static final class Hit {
        final Entity trash;
        final Entity other;

        Hit(Entity trash, Entity other) {
            this.trash = trash;
            this.other = other;
        }
    }

    private final World world = new World(new Vector2(), true);
    private final List<Hit> hits = new ArrayList<>();
    final List<Entity> objects = new ArrayList<>();
    final Entity ship;
    private final Vector2 destination = new Vector2(WIDTH / 2f, 2f);
    private float accumulator;
    private float spawnTimer = .55f;
    private float fireTimer = .15f;
    float elapsed;
    int lives = 3;
    int score;

    GameSession() {
        ship = create(Kind.SHIP, destination.x, destination.y, SHIP_HALF_WIDTH, SHIP_HALF_HEIGHT, 0);
        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {
                Entity first = (Entity) contact.getFixtureA().getBody().getUserData();
                Entity second = (Entity) contact.getFixtureB().getBody().getUserData();
                if (first.kind == Kind.TRASH) hits.add(new Hit(first, second));
                else if (second.kind == Kind.TRASH) hits.add(new Hit(second, first));
            }

            @Override public void endContact(Contact contact) {}
            @Override public void preSolve(Contact contact, Manifold oldManifold) {}
            @Override public void postSolve(Contact contact, ContactImpulse impulse) {}
        });
    }

    void steer(float x, float y) {
        destination.set(
            MathUtils.clamp(x, SHIP_HALF_WIDTH, WIDTH - SHIP_HALF_WIDTH),
            MathUtils.clamp(y, SHIP_HALF_HEIGHT, HEIGHT / 2f - SHIP_HALF_HEIGHT)
        );
    }

    void update(float delta, Audio audio) {
        accumulator += Math.min(delta, .1f);
        while (accumulator >= STEP && lives > 0) {
            accumulator -= STEP;
            elapsed += STEP;
            Vector2 position = ship.body.getPosition();
            ship.body.setLinearVelocity((destination.x - position.x) * 24f,
                (destination.y - position.y) * 24f);

            spawnTimer -= STEP;
            if (spawnTimer <= 0f) {
                spawnTrash();
                spawnTimer += Math.max(.40f, 1.15f - elapsed * .014f);
            }

            fireTimer -= STEP;
            if (fireTimer <= 0f) {
                fireTimer += FIRE_INTERVAL;
                Entity laser = create(Kind.LASER, position.x, position.y + .69f, .075f, .25f, 0);
                laser.body.setLinearVelocity(0, 15f);
                audio.fire();
            }

            world.step(STEP, 6, 2);
            resolveHits(audio);
            removeExpiredObjects();
        }
    }

    private void spawnTrash() {
        float size = MathUtils.random(.33f, .50f);
        float x = MathUtils.random(size, WIDTH - size);
        Entity trash = create(Kind.TRASH, x, HEIGHT + size, size, size,
            MathUtils.random(-130f, 130f));
        trash.body.setLinearVelocity(0, -MathUtils.random(3.0f, 4.5f));
    }

    private Entity create(Kind kind, float x, float y, float halfWidth, float halfHeight, float spin) {
        BodyDef definition = new BodyDef();
        definition.type = kind == Kind.SHIP ? BodyDef.BodyType.KinematicBody : BodyDef.BodyType.DynamicBody;
        definition.position.set(x, y);
        definition.fixedRotation = true;
        definition.allowSleep = false;
        Body body = world.createBody(definition);

        FixtureDef collider = new FixtureDef();
        collider.isSensor = true;
        collider.filter.categoryBits = (short) (1 << kind.ordinal());
        collider.filter.maskBits = kind == Kind.TRASH ? (short) 5 : (short) 2;
        if (kind == Kind.TRASH) {
            CircleShape circle = new CircleShape();
            circle.setRadius(halfWidth * .90f);
            collider.shape = circle;
        } else {
            PolygonShape box = new PolygonShape();
            box.setAsBox(halfWidth * .78f, halfHeight * .85f);
            collider.shape = box;
        }
        body.createFixture(collider);
        collider.shape.dispose();

        Entity entity = new Entity(kind, body, halfWidth, spin);
        body.setUserData(entity);
        if (kind != Kind.SHIP) objects.add(entity);
        return entity;
    }

    private void resolveHits(Audio audio) {
        // Resolve shots before ship impacts when both reach the same debris on one step.
        for (Hit hit : hits) {
            if (hit.other.kind == Kind.LASER && !hit.trash.removed && !hit.other.removed) {
                hit.trash.removed = true;
                hit.other.removed = true;
                score++;
                audio.destroy();
            }
        }
        for (Hit hit : hits) {
            if (hit.other.kind == Kind.SHIP && !hit.trash.removed && lives > 0) {
                hit.trash.removed = true;
                lives--;
                audio.destroy();
            }
        }
        hits.clear();
    }

    private void removeExpiredObjects() {
        for (int i = objects.size() - 1; i >= 0; i--) {
            Entity entity = objects.get(i);
            float y = entity.body.getPosition().y;
            if (entity.removed || y < -1f || y > HEIGHT + 1f) {
                world.destroyBody(entity.body);
                objects.remove(i);
            } else {
                entity.rotation += entity.spin * STEP;
            }
        }
    }

    @Override public void dispose() {
        world.dispose();
    }
}
