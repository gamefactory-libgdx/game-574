package com.dragonflap747686.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.dragonflap747686.app.Constants;
import com.dragonflap747686.app.MainGame;

/**
 * Pause overlay — shown when the player taps the pause button during gameplay.
 *
 * Resume: returns to the SAME game screen instance (game.setScreen(previousScreen))
 * Restart: creates a NEW game screen via restartAction.run()
 * Main Menu: navigates to MainMenuScreen
 *
 * CRITICAL: game.setScreen(previousScreen) triggers previousScreen.show(), which
 * re-registers the input processor — preventing the "pause stops working after first
 * press" bug.
 */
public class PauseScreen extends ScreenAdapter {

    private final MainGame         game;
    private final Screen           previousScreen;
    private final Runnable         restartAction;
    private final OrthographicCamera camera;
    private final StretchViewport  viewport;
    private final Stage            stage;
    private final ShapeRenderer    sr;
    private final GlyphLayout      layout = new GlyphLayout();

    // Button bounds
    private final Rectangle resumeRect;
    private final Rectangle restartRect;
    private final Rectangle menuRect;

    // Panel dimensions
    private static final float PANEL_W = 340f;
    private static final float PANEL_H = 280f;

    // Accent #E53935
    private static final Color ACCENT = new Color(229f / 255f, 57f / 255f, 53f / 255f, 1f);

    public PauseScreen(MainGame game, Screen previousScreen, Runnable restartAction) {
        this.game           = game;
        this.previousScreen = previousScreen;
        this.restartAction  = restartAction;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        float cx = Constants.WORLD_WIDTH  / 2f;
        float cy = Constants.WORLD_HEIGHT / 2f;

        resumeRect  = new Rectangle(cx - Constants.BTN_WIDE_W / 2f, cy + 30f,
                                    Constants.BTN_WIDE_W, Constants.BTN_WIDE_H);
        restartRect = new Rectangle(cx - Constants.BTN_WIDE_W / 2f, cy - 50f,
                                    Constants.BTN_WIDE_W, Constants.BTN_WIDE_H);
        menuRect    = new Rectangle(cx - Constants.BTN_MED_W  / 2f, cy - 130f,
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
                        // Back key = resume
                        game.setScreen(previousScreen);
                        return true;
                    }
                    return false;
                }

                @Override
                public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                    Vector3 t = new Vector3(screenX, screenY, 0);
                    camera.unproject(t);

                    if (resumeRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(previousScreen); // same instance → show() re-registers input
                        return true;
                    }
                    if (restartRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        restartAction.run(); // creates fresh game screen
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
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        sr.setProjectionMatrix(camera.combined);

        float cx = Constants.WORLD_WIDTH  / 2f;
        float cy = Constants.WORLD_HEIGHT / 2f;

        // Dark full-screen overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.75f);
        sr.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        sr.end();

        // Panel
        float px = cx - PANEL_W / 2f;
        float py = cy - PANEL_H / 2f;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(26f / 255f, 10f / 255f, 0f, 0.97f);
        fillRounded(px, py, PANEL_W, PANEL_H, 18f);
        sr.end();

        // "PAUSED" title
        game.batch.begin();
        game.fontTitle.setColor(ACCENT);
        layout.setText(game.fontTitle, "PAUSED");
        game.fontTitle.draw(game.batch, "PAUSED",
                cx - layout.width / 2f,
                py + PANEL_H - 18f);
        game.batch.end();

        // Buttons
        UiFactory.drawButton(sr, game.batch, game.fontBody, "RESUME",
                resumeRect.x, resumeRect.y, resumeRect.width, resumeRect.height);
        UiFactory.drawButton(sr, game.batch, game.fontBody, "RESTART",
                restartRect.x, restartRect.y, restartRect.width, restartRect.height);
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "MAIN MENU",
                menuRect.x, menuRect.y, menuRect.width, menuRect.height);

        stage.act(delta);
        stage.draw();
    }

    private void fillRounded(float x, float y, float w, float h, float r) {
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
