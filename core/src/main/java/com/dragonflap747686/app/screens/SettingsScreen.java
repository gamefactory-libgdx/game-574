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
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.dragonflap747686.app.Constants;
import com.dragonflap747686.app.MainGame;

public class SettingsScreen extends ScreenAdapter {

    private final MainGame          game;
    private final OrthographicCamera camera;
    private final StretchViewport   viewport;
    private final Stage             stage;
    private final ShapeRenderer     sr;
    private final GlyphLayout       layout = new GlyphLayout();

    private final Texture bgTexture;

    // Toggle bounds
    private final Rectangle musicToggleRect;
    private final Rectangle sfxToggleRect;
    private final Rectangle menuRect;

    // Toggle state (local copy — saved immediately on change)
    private boolean musicOn;
    private boolean sfxOn;

    // Toggle visual sizes
    private static final float TOGGLE_W = 80f;
    private static final float TOGGLE_H = 44f;

    public SettingsScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        bgTexture = game.manager.get("ui/settings_bg.png", Texture.class);

        // Load saved state
        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
        musicOn = prefs.getBoolean(Constants.PREF_MUSIC, true);
        sfxOn   = prefs.getBoolean(Constants.PREF_SFX,   true);
        game.musicEnabled = musicOn;
        game.sfxEnabled   = sfxOn;

        // Layout: rows centred in landscape 854 x 480
        float cx         = Constants.WORLD_WIDTH  / 2f;
        float rowMusicY  = 300f;
        float rowSfxY    = 210f;
        float menuY      =  50f;

        musicToggleRect = new Rectangle(cx + 60f, rowMusicY + (60f - TOGGLE_H) / 2f, TOGGLE_W, TOGGLE_H);
        sfxToggleRect   = new Rectangle(cx + 60f, rowSfxY   + (60f - TOGGLE_H) / 2f, TOGGLE_W, TOGGLE_H);
        menuRect        = new Rectangle(cx - Constants.BTN_MED_W / 2f, menuY,
                                        Constants.BTN_MED_W, Constants.BTN_MED_H);
    }

    @Override
    public void show() {
        setupInput();
    }

    private void setupInput() {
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
                    Vector3 t = new Vector3(screenX, screenY, 0);
                    camera.unproject(t);

                    if (musicToggleRect.contains(t.x, t.y)) {
                        musicOn = !musicOn;
                        game.musicEnabled = musicOn;
                        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
                        prefs.putBoolean(Constants.PREF_MUSIC, musicOn);
                        prefs.flush();
                        if (game.currentMusic != null) {
                            if (musicOn) game.currentMusic.play();
                            else         game.currentMusic.pause();
                        }
                        playSound("sounds/sfx/sfx_toggle.ogg");
                        return true;
                    }
                    if (sfxToggleRect.contains(t.x, t.y)) {
                        sfxOn = !sfxOn;
                        game.sfxEnabled = sfxOn;
                        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
                        prefs.putBoolean(Constants.PREF_SFX, sfxOn);
                        prefs.flush();
                        if (sfxOn) playSound("sounds/sfx/sfx_toggle.ogg");
                        return true;
                    }
                    if (menuRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_back.ogg");
                        game.setScreen(new MainMenuScreen(game));
                        return true;
                    }
                    return false;
                }
            }, stage));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(26f/255f, 10f/255f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        sr.setProjectionMatrix(camera.combined);

        // Background
        game.batch.begin();
        game.batch.draw(bgTexture, 0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // Title
        game.batch.begin();
        game.fontTitle.setColor(Color.WHITE);
        layout.setText(game.fontTitle, "SETTINGS");
        game.fontTitle.draw(game.batch, "SETTINGS",
                (Constants.WORLD_WIDTH - layout.width) / 2f,
                Constants.WORLD_HEIGHT - 30f);
        game.batch.end();

        // Row labels + toggle switches
        float cx       = Constants.WORLD_WIDTH / 2f;
        float labelX   = cx - 200f;

        drawToggleRow("MUSIC", labelX, 300f, musicToggleRect, musicOn);
        drawToggleRow("SOUND FX", labelX, 210f, sfxToggleRect, sfxOn);

        // Main Menu button
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "MAIN MENU",
                menuRect.x, menuRect.y, menuRect.width, menuRect.height);

        stage.act(delta);
        stage.draw();
    }

    private void drawToggleRow(String label, float labelX, float rowY, Rectangle toggleRect, boolean on) {
        float rowH = 60f;

        // Row label
        game.batch.begin();
        game.fontBody.setColor(Color.WHITE);
        layout.setText(game.fontBody, label);
        game.fontBody.draw(game.batch, label, labelX, rowY + (rowH + layout.height) / 2f);
        game.batch.end();

        // Toggle background
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        // Track
        if (on) {
            sr.setColor(1f, 111f/255f, 0f, 1f);   // #FF6F00
        } else {
            sr.setColor(0.3f, 0.3f, 0.3f, 1f);
        }
        float r = toggleRect.height / 2f;
        fillRoundedRect(toggleRect.x, toggleRect.y, toggleRect.width, toggleRect.height, r);
        // Thumb
        sr.setColor(Color.WHITE);
        float thumbX = on ? toggleRect.x + toggleRect.width - r - 4f : toggleRect.x + r + 4f;
        sr.circle(thumbX, toggleRect.y + r, r - 4f, 20);
        sr.end();
    }

    private void fillRoundedRect(float x, float y, float w, float h, float r) {
        sr.rect(x + r,     y,     w - 2 * r, h);
        sr.rect(x,         y + r, r,         h - 2 * r);
        sr.rect(x + w - r, y + r, r,         h - 2 * r);
        sr.circle(x + r,       y + r,     r, 20);
        sr.circle(x + w - r,   y + r,     r, 20);
        sr.circle(x + r,       y + h - r, r, 20);
        sr.circle(x + w - r,   y + h - r, r, 20);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        sr.dispose();
    }

    private void playSound(String path) {
        if (game.sfxEnabled)
            game.manager.get(path, Sound.class).play(1f);
    }
}
