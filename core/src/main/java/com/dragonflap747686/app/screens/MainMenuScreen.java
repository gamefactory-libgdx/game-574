package com.dragonflap747686.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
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

public class MainMenuScreen extends ScreenAdapter {

    private final MainGame         game;
    private final OrthographicCamera camera;
    private final StretchViewport  viewport;
    private final Stage            stage;
    private final ShapeRenderer    sr;
    private final GlyphLayout      layout = new GlyphLayout();

    private final Texture bgTexture;

    // Button bounds (world coords)
    private final Rectangle playRect;
    private final Rectangle leaderboardRect;
    private final Rectangle settingsRect;

    public MainMenuScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        bgTexture = game.manager.get("ui/main_menu_bg.png", Texture.class);

        // Layout: landscape 854 x 480
        float cx = Constants.WORLD_WIDTH / 2f;
        playRect        = new Rectangle(cx - Constants.BTN_WIDE_W / 2f, 220f,
                                        Constants.BTN_WIDE_W, Constants.BTN_WIDE_H);
        leaderboardRect = new Rectangle(cx - Constants.BTN_MED_W / 2f, 140f,
                                        Constants.BTN_MED_W, Constants.BTN_MED_H);
        settingsRect    = new Rectangle(cx - Constants.BTN_MED_W / 2f,  60f,
                                        Constants.BTN_MED_W, Constants.BTN_MED_H);
    }

    @Override
    public void show() {
        game.playMusic("sounds/music/music_menu.ogg");
        setupInput();
    }

    private void setupInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(
            new InputAdapter() {
                @Override
                public boolean keyDown(int keycode) {
                    if (keycode == Input.Keys.BACK) {
                        Gdx.app.exit();
                        return true;
                    }
                    return false;
                }

                @Override
                public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                    Vector3 t = new Vector3(screenX, screenY, 0);
                    camera.unproject(t);

                    if (playRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(new CastleSelectScreen(game));
                        return true;
                    }
                    if (leaderboardRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(new LeaderboardScreen(game));
                        return true;
                    }
                    if (settingsRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(new SettingsScreen(game));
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

        // Buttons
        UiFactory.drawButton(sr, game.batch, game.fontBody,  "PLAY",
                playRect.x, playRect.y, playRect.width, playRect.height);
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "LEADERBOARD",
                leaderboardRect.x, leaderboardRect.y, leaderboardRect.width, leaderboardRect.height);
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "SETTINGS",
                settingsRect.x, settingsRect.y, settingsRect.width, settingsRect.height);

        // Title
        game.batch.begin();
        game.fontTitle.setColor(1f, 1f, 1f, 1f);
        layout.setText(game.fontTitle, "DRAGON FLAP");
        game.fontTitle.draw(game.batch, "DRAGON FLAP",
                (Constants.WORLD_WIDTH - layout.width) / 2f,
                Constants.WORLD_HEIGHT - 30f);
        game.batch.end();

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
