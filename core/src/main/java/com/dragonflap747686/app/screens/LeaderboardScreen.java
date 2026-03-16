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

public class LeaderboardScreen extends ScreenAdapter {

    private final MainGame          game;
    private final OrthographicCamera camera;
    private final StretchViewport   viewport;
    private final Stage             stage;
    private final ShapeRenderer     sr;
    private final GlyphLayout       layout = new GlyphLayout();

    private final Texture bgTexture;

    private final int[]    scores;
    private final Rectangle menuRect;

    // Accent colour #E53935
    private static final Color ACCENT = new Color(229f/255f, 57f/255f, 53f/255f, 1f);
    // Gold for top-3 rows
    private static final Color GOLD   = new Color(1f, 215f/255f, 0f, 0.25f);

    public LeaderboardScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        bgTexture = game.manager.get("ui/leaderboard_bg.png", Texture.class);

        // Load top-10 scores
        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
        scores = new int[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_LB_SCORE_PREFIX + i, 0);
        }

        float cx = Constants.WORLD_WIDTH / 2f;
        menuRect = new Rectangle(cx - Constants.BTN_MED_W / 2f, 18f,
                                 Constants.BTN_MED_W, Constants.BTN_MED_H);
    }

    // -------------------------------------------------------------------------
    // Static helper — saves a new score into the SharedPreferences top-10 list.
    // -------------------------------------------------------------------------

    /** Insert {@code score} into the persisted top-10 list (sorted descending). */
    public static void addScore(int score) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
        int[] list = new int[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            list[i] = prefs.getInteger(Constants.PREF_LB_SCORE_PREFIX + i, 0);
        }

        // Insert & sort descending
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            if (score > list[i]) {
                // Shift tail down, insert here
                for (int j = Constants.LEADERBOARD_SIZE - 1; j > i; j--) {
                    list[j] = list[j - 1];
                }
                list[i] = score;
                break;
            }
        }

        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            prefs.putInteger(Constants.PREF_LB_SCORE_PREFIX + i, list[i]);
        }
        prefs.flush();
    }

    // -------------------------------------------------------------------------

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
        layout.setText(game.fontTitle, "LEADERBOARD");
        game.fontTitle.draw(game.batch, "LEADERBOARD",
                (Constants.WORLD_WIDTH - layout.width) / 2f,
                Constants.WORLD_HEIGHT - 20f);
        game.batch.end();

        // Rows
        float rowH     = 28f;
        float rowGap   = 8f;
        float listTop  = Constants.WORLD_HEIGHT - 80f;
        float listLeft = Constants.WORLD_WIDTH  / 2f - 200f;
        float listW    = 400f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            float rowY = listTop - i * (rowH + rowGap);

            // Highlight top-3
            if (i < 3 && scores[i] > 0) {
                sr.begin(ShapeRenderer.ShapeType.Filled);
                sr.setColor(GOLD);
                sr.rect(listLeft - 6f, rowY - 4f, listW + 12f, rowH + 4f);
                sr.end();
            }

            game.batch.begin();
            // Rank number
            String rank = (i + 1) + ".";
            if (i < 3) {
                ACCENT.a = 1f;
                game.fontSmall.setColor(ACCENT);
            } else {
                game.fontSmall.setColor(Color.WHITE);
            }
            game.fontSmall.draw(game.batch, rank, listLeft, rowY + rowH);

            // Score — show dash if empty
            String entry = scores[i] > 0 ? scores[i] + "m" : "---";
            game.fontSmall.setColor(Color.WHITE);
            layout.setText(game.fontSmall, entry);
            game.fontSmall.draw(game.batch, entry,
                    listLeft + listW - layout.width,
                    rowY + rowH);
            game.batch.end();
        }

        // Main Menu button
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "MAIN MENU",
                menuRect.x, menuRect.y, menuRect.width, menuRect.height);

        stage.act(delta);
        stage.draw();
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
