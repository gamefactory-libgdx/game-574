package com.dragonflap747686.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.dragonflap747686.app.Constants;
import com.dragonflap747686.app.MainGame;

/**
 * Abstract base for the three zone gameplay screens (Burning Citadel,
 * Frozen Keep, Shadow Fortress). Implements the full Dragon Flap game loop;
 * subclasses provide zone-specific theming.
 */
public abstract class BaseGameScreen extends ScreenAdapter {

    // ------------------------------------------------------------------ deps
    protected final MainGame game;
    private final OrthographicCamera camera;
    private final StretchViewport    viewport;
    private final Stage              stage;
    private final ShapeRenderer      sr;

    // ---------------------------------------------------------------- assets
    private final Texture dragonTex;
    private final Texture gemTex;

    // ------------------------------------------------------------ dragon state
    private float dragonY;
    private float dragonVelY;
    private float dragonAngle; // visual tilt in degrees

    private final Color dragonTint = new Color(Color.WHITE);

    // persistent dragon hit-rect — updated every frame via set()
    private final Rectangle dragonRect = new Rectangle();

    // ----------------------------------------------------------- tower system
    private static final class TowerPair {
        float x;
        float gapCenterY;
        boolean passed;
        boolean hasGem;
        float   gemY;
        boolean gemCollected;
        final Rectangle bottomRect = new Rectangle();
        final Rectangle topRect    = new Rectangle();
        final Rectangle gemRect    = new Rectangle();
    }

    private final Array<TowerPair> towers     = new Array<>();
    private float spawnTimer;

    // ----------------------------------------------------------------- stats
    private int   distanceMetres;
    private float distanceAccum;
    private int   gemsCollected;

    // --------------------------------------------------------------- powerups
    private boolean shieldActive;
    private float   shieldTimer;
    private boolean shieldUsed;   // true after shield absorbs one hit
    private boolean magnetActive;
    private float   magnetTimer;
    private boolean doubleScore;
    private float   doubleScoreTimer;

    // ------------------------------------------------------------------ state
    private boolean gameOver;
    private boolean pendingGameOver; // set true → navigates at end of render

    // ------------------------------------------------------------ HUD buttons
    private final Rectangle pauseRect;

    // ============================================================ ABSTRACT API
    /** The background texture for this zone. */
    protected abstract Texture getBackground();
    /** Fill colour for the tower obstacles. */
    protected abstract Color getTowerFill();
    /** Cap colour (darker accent strip at tower mouth). */
    protected abstract Color getTowerCap();
    /** Scroll speed (world units / second). */
    protected abstract float getScrollSpeed();
    /** Vertical gap between top and bottom tower (world units). */
    protected abstract float getGapWidth();
    /** Time between tower pair spawns (seconds). */
    protected abstract float getSpawnInterval();
    /** Runnable that creates a fresh instance of this zone screen. Used by PauseScreen restart. */
    protected abstract Runnable getRestartAction();

    // ================================================================ INIT ===

    public BaseGameScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        dragonTex = game.manager.get("ui/dragon_sprite_idle.png", Texture.class);
        gemTex    = game.manager.get("ui/gem_collectible.png",    Texture.class);

        // Load and consume power-ups for this run
        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
        shieldActive = prefs.getBoolean(Constants.PREF_SHIELD,   false);
        magnetActive = prefs.getBoolean(Constants.PREF_MAGNET,   false);
        doubleScore  = prefs.getBoolean(Constants.PREF_2X_SCORE, false);

        if (shieldActive || magnetActive || doubleScore) {
            prefs.putBoolean(Constants.PREF_SHIELD,   false);
            prefs.putBoolean(Constants.PREF_MAGNET,   false);
            prefs.putBoolean(Constants.PREF_2X_SCORE, false);
            prefs.flush();
        }
        shieldTimer      = shieldActive ? Constants.SHIELD_DURATION : 0f;
        magnetTimer      = magnetActive ? Constants.MAGNET_DURATION : 0f;
        doubleScoreTimer = doubleScore  ? 60f : 0f; // 60 s of 2x

        // Skin tint
        int skin = prefs.getInteger(Constants.PREF_SKIN, 0);
        if      (skin == 1) dragonTint.set(0.3f, 0.9f, 1f, 1f);   // Frost Drake — cyan
        else if (skin == 2) dragonTint.set(0.7f, 0.3f, 1f, 1f);   // Shadow Wyrm — purple
        // else default WHITE

        // Spawn timer — 3 s grace period at start
        spawnTimer = 3f;

        // Dragon start
        dragonY    = Constants.DRAGON_START_Y - Constants.DRAGON_HEIGHT / 2f;
        dragonVelY = 0f;
        dragonAngle = 0f;

        // Pause button (top-centre area, 60×40)
        pauseRect = new Rectangle(
            Constants.WORLD_WIDTH  / 2f - 30f,
            Constants.WORLD_HEIGHT - 52f,
            60f, 40f);
    }

    // ================================================================ SCREEN =

    @Override
    public void show() {
        game.playMusic("sounds/music/music_gameplay.ogg");
        registerInput();
    }

    /** Always re-registers input — called from show() so returning from PauseScreen restores it. */
    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(
            new InputAdapter() {
                @Override
                public boolean keyDown(int keycode) {
                    if (keycode == Input.Keys.BACK) {
                        game.setScreen(new MainMenuScreen(game));
                        return true;
                    }
                    return false;
                }

                @Override
                public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                    if (gameOver) return false;

                    Vector3 t = new Vector3(screenX, screenY, 0);
                    camera.unproject(t);

                    if (pauseRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(new PauseScreen(game, BaseGameScreen.this, getRestartAction()));
                        return true;
                    }
                    // Tap anywhere else = flap
                    flap();
                    return true;
                }
            }, stage));
    }

    // ================================================================ UPDATE =

    private void flap() {
        dragonVelY = Constants.FLAP_IMPULSE;
        playSound("sounds/sfx/sfx_jump.ogg");
    }

    private void update(float delta) {
        if (gameOver) return;

        // --- Dragon physics ---
        dragonVelY += Constants.GRAVITY * delta;
        if (dragonVelY < Constants.MAX_FALL_SPEED) dragonVelY = Constants.MAX_FALL_SPEED;
        dragonY    += dragonVelY * delta;

        // Smooth visual tilt toward target
        float targetAngle = MathUtils.clamp(dragonVelY * 0.05f, -60f, 30f);
        dragonAngle += (targetAngle - dragonAngle) * 12f * delta;

        // Update hit-rect (inset by 10 on each side for forgiving hit detection)
        final float inset = 10f;
        dragonRect.set(
            Constants.DRAGON_START_X + inset,
            dragonY + inset,
            Constants.DRAGON_WIDTH  - inset * 2f,
            Constants.DRAGON_HEIGHT - inset * 2f);

        // --- Power-up timers ---
        if (shieldActive) {
            shieldTimer -= delta;
            if (shieldTimer <= 0) { shieldActive = false; }
        }
        if (magnetActive) {
            magnetTimer -= delta;
            if (magnetTimer <= 0) { magnetActive = false; }
        }
        if (doubleScore) {
            doubleScoreTimer -= delta;
            if (doubleScoreTimer <= 0) { doubleScore = false; }
        }

        // --- Distance ---
        float speed = getScrollSpeed();
        float scoreMultiplier = doubleScore ? 2f : 1f;
        distanceAccum  += speed * delta * Constants.DISTANCE_SCALE * scoreMultiplier;
        distanceMetres  = (int) distanceAccum;

        // --- Tower spawn ---
        spawnTimer -= delta;
        if (spawnTimer <= 0f) {
            spawnTower();
            spawnTimer = getSpawnInterval();
        }

        // --- Tower update + collision ---
        float gap = getGapWidth();
        for (int i = towers.size - 1; i >= 0; i--) {
            TowerPair tp = towers.get(i);
            tp.x -= speed * delta;

            float gapBottom = tp.gapCenterY - gap / 2f;
            float gapTop    = tp.gapCenterY + gap / 2f;

            tp.bottomRect.set(tp.x, 0, Constants.TOWER_WIDTH, gapBottom);
            tp.topRect   .set(tp.x, gapTop, Constants.TOWER_WIDTH,
                              Constants.WORLD_HEIGHT - gapTop);
            tp.gemRect   .set(tp.x + Constants.TOWER_WIDTH / 2f - Constants.GEM_WIDTH  / 2f,
                              tp.gemY,
                              Constants.GEM_WIDTH, Constants.GEM_HEIGHT);

            // Magnet auto-collect
            if (tp.hasGem && !tp.gemCollected && magnetActive) {
                float dx = Constants.DRAGON_START_X + Constants.DRAGON_WIDTH  / 2f
                         - (tp.gemRect.x + Constants.GEM_WIDTH  / 2f);
                float dy = dragonY            + Constants.DRAGON_HEIGHT / 2f
                         - (tp.gemY          + Constants.GEM_HEIGHT / 2f);
                if ((float) Math.sqrt(dx * dx + dy * dy) <= Constants.MAGNET_RADIUS) {
                    collectGem(tp);
                }
            }

            // Touch collect
            if (tp.hasGem && !tp.gemCollected && dragonRect.overlaps(tp.gemRect)) {
                collectGem(tp);
            }

            // Tower collision
            if (dragonRect.overlaps(tp.bottomRect) || dragonRect.overlaps(tp.topRect)) {
                if (shieldActive && !shieldUsed) {
                    shieldUsed   = true;
                    shieldActive = false;
                    playSound("sounds/sfx/sfx_hit.ogg");
                } else if (!shieldUsed || !shieldActive) {
                    triggerGameOver();
                    return; // stop processing — screen transition pending
                }
            }

            // Remove off-screen
            if (tp.x + Constants.TOWER_WIDTH < 0) {
                towers.removeIndex(i);
            }
        }

        // --- Screen boundary ---
        if (dragonY + Constants.DRAGON_HEIGHT > Constants.WORLD_HEIGHT || dragonY < 0) {
            if (shieldActive && !shieldUsed) {
                shieldUsed   = true;
                shieldActive = false;
                dragonY      = MathUtils.clamp(dragonY, 0f,
                                Constants.WORLD_HEIGHT - Constants.DRAGON_HEIGHT);
                dragonVelY   = 0f;
                playSound("sounds/sfx/sfx_hit.ogg");
            } else {
                triggerGameOver();
            }
        }
    }

    private void spawnTower() {
        float gap       = getGapWidth();
        float minCenter = gap / 2f + 40f;
        float maxCenter = Constants.WORLD_HEIGHT - gap / 2f - 40f;
        float center    = MathUtils.random(minCenter, maxCenter);

        TowerPair tp   = new TowerPair();
        tp.x           = Constants.WORLD_WIDTH + 10f;
        tp.gapCenterY  = center;
        tp.hasGem      = MathUtils.random() < Constants.GEM_SPAWN_CHANCE;
        tp.gemY        = center - Constants.GEM_HEIGHT / 2f;
        towers.add(tp);
    }

    private void collectGem(TowerPair tp) {
        tp.gemCollected = true;
        gemsCollected++;
        Preferences prefs   = Gdx.app.getPreferences(Constants.PREF_FILE);
        int balance         = prefs.getInteger(Constants.PREF_GEM_BALANCE, 0) + 1;
        prefs.putInteger(Constants.PREF_GEM_BALANCE, balance);
        prefs.flush();
        playSound("sounds/sfx/sfx_coin.ogg");
    }

    private void triggerGameOver() {
        if (gameOver) return;
        gameOver        = true;
        pendingGameOver = true;
        playSound("sounds/sfx/sfx_game_over.ogg");
    }

    // ================================================================ RENDER =

    @Override
    public void render(float delta) {
        update(delta);

        // Navigate only after current render pass completes
        if (pendingGameOver) {
            game.setScreen(new GameOverScreen(game, distanceMetres, gemsCollected));
            return;
        }

        Gdx.gl.glClearColor(26f / 255f, 10f / 255f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        sr.setProjectionMatrix(camera.combined);

        // Background
        game.batch.begin();
        game.batch.draw(getBackground(), 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        drawTowers();
        drawGems();
        drawDragon();
        drawShieldEffect();
        drawHud();

        // Pause button
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "||",
                pauseRect.x, pauseRect.y, pauseRect.width, pauseRect.height);

        stage.act(delta);
        stage.draw();
    }

    private void drawTowers() {
        float gap = getGapWidth();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Tower body
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(getTowerFill());
        for (TowerPair tp : towers) {
            float gapBottom = tp.gapCenterY - gap / 2f;
            float gapTop    = tp.gapCenterY + gap / 2f;
            sr.rect(tp.x, 0,     Constants.TOWER_WIDTH, gapBottom);
            sr.rect(tp.x, gapTop, Constants.TOWER_WIDTH, Constants.WORLD_HEIGHT - gapTop);
        }
        sr.end();

        // Tower cap strips (darker accent at tower mouth)
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(getTowerCap());
        float capH = 20f;
        float capW = Constants.TOWER_WIDTH + 12f;
        for (TowerPair tp : towers) {
            float gapBottom = tp.gapCenterY - gap / 2f;
            float gapTop    = tp.gapCenterY + gap / 2f;
            sr.rect(tp.x - 6f, gapBottom - capH, capW, capH);
            sr.rect(tp.x - 6f, gapTop,            capW, capH);
        }
        sr.end();
    }

    private void drawGems() {
        game.batch.begin();
        game.batch.setColor(Color.WHITE);
        for (TowerPair tp : towers) {
            if (tp.hasGem && !tp.gemCollected) {
                game.batch.draw(gemTex, tp.gemRect.x, tp.gemRect.y,
                                Constants.GEM_WIDTH, Constants.GEM_HEIGHT);
            }
        }
        game.batch.end();
    }

    private void drawDragon() {
        game.batch.begin();
        game.batch.setColor(dragonTint);
        game.batch.draw(dragonTex,
                Constants.DRAGON_START_X,
                dragonY,
                Constants.DRAGON_WIDTH  / 2f,   // origin X
                Constants.DRAGON_HEIGHT / 2f,   // origin Y
                Constants.DRAGON_WIDTH,
                Constants.DRAGON_HEIGHT,
                1f, 1f,
                dragonAngle,
                0, 0, dragonTex.getWidth(), dragonTex.getHeight(),
                false, false);
        game.batch.setColor(Color.WHITE);
        game.batch.end();
    }

    private void drawShieldEffect() {
        if (!shieldActive) return;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.3f, 0.9f, 1f, 0.8f);
        sr.circle(
            Constants.DRAGON_START_X + Constants.DRAGON_WIDTH  / 2f,
            dragonY                  + Constants.DRAGON_HEIGHT / 2f,
            Constants.DRAGON_WIDTH * 0.75f,
            24);
        sr.end();
    }

    private void drawHud() {
        game.batch.begin();

        // Distance — top-left
        game.fontHud.setColor(Color.WHITE);
        game.fontHud.draw(game.batch, distanceMetres + "m",
                Constants.HUD_PADDING,
                Constants.WORLD_HEIGHT - Constants.HUD_PADDING);

        // Gem count — top-right
        float gemIconX = Constants.WORLD_WIDTH - Constants.HUD_PADDING
                       - Constants.GEM_WIDTH - 50f;
        float gemIconY = Constants.WORLD_HEIGHT - Constants.HUD_PADDING
                       - Constants.GEM_HEIGHT;
        game.batch.draw(gemTex, gemIconX, gemIconY,
                        Constants.GEM_WIDTH, Constants.GEM_HEIGHT);
        game.fontHud.setColor(Color.WHITE);
        game.fontHud.draw(game.batch, String.valueOf(gemsCollected),
                Constants.WORLD_WIDTH - Constants.HUD_PADDING - 44f,
                Constants.WORLD_HEIGHT - Constants.HUD_PADDING);

        // Active power-up indicators
        float indY = Constants.WORLD_HEIGHT - 70f;
        if (shieldActive) {
            game.fontSmall.setColor(0.3f, 0.9f, 1f, 1f);
            game.fontSmall.draw(game.batch, "SHIELD", Constants.HUD_PADDING, indY);
            indY -= 26f;
        }
        if (magnetActive) {
            game.fontSmall.setColor(1f, 215f / 255f, 0f, 1f);
            game.fontSmall.draw(game.batch, "MAGNET", Constants.HUD_PADDING, indY);
            indY -= 26f;
        }
        if (doubleScore) {
            game.fontSmall.setColor(1f, 111f / 255f, 0f, 1f);
            game.fontSmall.draw(game.batch, "2X", Constants.HUD_PADDING, indY);
        }

        game.batch.end();
    }

    // ================================================================ MISC ===

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        sr.dispose();
    }

    protected void playSound(String path) {
        if (game.sfxEnabled)
            game.manager.get(path, Sound.class).play(1f);
    }
}
