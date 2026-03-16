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

public class GameOverScreen extends ScreenAdapter {

    private final MainGame          game;
    private final OrthographicCamera camera;
    private final StretchViewport   viewport;
    private final Stage             stage;
    private final ShapeRenderer     sr;
    private final GlyphLayout       layout = new GlyphLayout();

    private final Texture bgOverlay;   // game_over_panel texture used as panel decoration
    private final int     score;
    private final int     gems;        // extra = gems collected this run
    private final int     highScore;

    // Button bounds
    private final Rectangle retryRect;
    private final Rectangle menuRect;

    // Panel bounds for dark overlay
    private static final float OVERLAY_ALPHA = 0.65f;

    // Accent colour #E53935
    private static final Color ACCENT = new Color(229f/255f, 57f/255f, 53f/255f, 1f);

    public GameOverScreen(MainGame game, int score, int extra) {
        this.game  = game;
        this.score = score;
        this.gems  = extra;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        bgOverlay = game.manager.get("ui/game_over_panel.png", Texture.class);

        // Persist high score
        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
        int saved = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (score > saved) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
            prefs.flush();
            highScore = score;
        } else {
            highScore = saved;
        }

        // Save to leaderboard
        LeaderboardScreen.addScore(score);

        // Button layout: panel centred in 854 x 480
        float cx = Constants.WORLD_WIDTH  / 2f;
        float cy = Constants.WORLD_HEIGHT / 2f;
        retryRect = new Rectangle(cx - Constants.BTN_WIDE_W / 2f, cy - 90f,
                                  Constants.BTN_WIDE_W, Constants.BTN_WIDE_H);
        menuRect  = new Rectangle(cx - Constants.BTN_MED_W / 2f, cy - 170f,
                                  Constants.BTN_MED_W, Constants.BTN_MED_H);
    }

    @Override
    public void show() {
        game.playMusicOnce("sounds/music/music_game_over.ogg");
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

                    if (retryRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(new CastleSelectScreen(game)); // fresh instance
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

        float cx = Constants.WORLD_WIDTH  / 2f;
        float cy = Constants.WORLD_HEIGHT / 2f;

        // Dark overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, OVERLAY_ALPHA);
        sr.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        sr.end();

        // Panel background (#1A0A00 slightly lighter)
        float pw = Constants.PANEL_WIDTH;
        float ph = Constants.PANEL_HEIGHT;
        float px = cx - pw / 2f;
        float py = cy - ph / 2f;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(40f/255f, 18f/255f, 0f, 0.95f);
        drawRoundedRect(px, py, pw, ph, 18f);
        sr.end();

        // Panel decoration (game_over_panel texture as top strip)
        game.batch.begin();
        game.batch.draw(bgOverlay, px, py + ph - 80f, pw, 80f);
        game.batch.end();

        // "GAME OVER" title
        game.batch.begin();
        ACCENT.a = 1f;
        game.fontTitle.setColor(ACCENT);
        layout.setText(game.fontTitle, "GAME OVER");
        game.fontTitle.draw(game.batch, "GAME OVER",
                cx - layout.width / 2f, py + ph - 30f);

        // Stats
        game.fontBody.setColor(Color.WHITE);
        String distLine  = "Distance: " + score + "m";
        String gemLine   = "Gems: " + gems;
        String highLine  = "Best: " + highScore + "m";

        layout.setText(game.fontBody, distLine);
        game.fontBody.draw(game.batch, distLine, cx - layout.width / 2f, cy + 60f);

        layout.setText(game.fontBody, gemLine);
        game.fontBody.draw(game.batch, gemLine, cx - layout.width / 2f, cy + 20f);

        game.fontSmall.setColor(0.8f, 0.8f, 0.8f, 1f);
        layout.setText(game.fontSmall, highLine);
        game.fontSmall.draw(game.batch, highLine, cx - layout.width / 2f, cy - 20f);

        game.batch.end();

        // Buttons
        UiFactory.drawButton(sr, game.batch, game.fontBody,  "PLAY AGAIN",
                retryRect.x, retryRect.y, retryRect.width, retryRect.height);
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "MAIN MENU",
                menuRect.x, menuRect.y, menuRect.width, menuRect.height);

        stage.act(delta);
        stage.draw();
    }

    private void drawRoundedRect(float x, float y, float w, float h, float r) {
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
