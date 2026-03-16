package com.dragonflap747686.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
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

/**
 * Castle select screen — lets the player choose one of three zones before
 * entering gameplay. Landscape layout (854 × 480): three cards arranged
 * horizontally, centred vertically, with Main Menu and Shop buttons below.
 */
public class CastleSelectScreen extends ScreenAdapter {

    private final MainGame          game;
    private final OrthographicCamera camera;
    private final StretchViewport   viewport;
    private final Stage             stage;
    private final ShapeRenderer     sr;
    private final GlyphLayout       layout = new GlyphLayout();

    private final Texture bgTexture;
    private final Texture cardBurning;
    private final Texture cardFrozen;
    private final Texture cardShadow;

    // Card hit rectangles
    private final Rectangle burningRect;
    private final Rectangle frozenRect;
    private final Rectangle shadowRect;
    private final Rectangle menuRect;
    private final Rectangle shopRect;

    // Colours
    private static final Color FIRE_ORANGE  = new Color(1f,   111f / 255f, 0f,   1f);
    private static final Color ICE_CYAN     = new Color(0.3f, 0.82f,        1f,   1f);
    private static final Color SHADOW_PURP  = new Color(0.37f, 0.21f,       0.69f,1f);
    private static final Color BADGE_RED    = new Color(0.90f, 0.20f, 0.20f, 1f);
    private static final Color BADGE_GREEN  = new Color(0.20f, 0.75f, 0.20f, 1f);
    private static final Color BADGE_YELLOW = new Color(0.95f, 0.80f, 0.10f, 1f);
    private static final Color CARD_BG      = new Color(26f / 255f, 14f / 255f, 4f / 255f, 0.92f);

    // Card layout
    private static final float CARD_W  = Constants.CARD_WIDTH;   // 240
    private static final float CARD_H  = Constants.CARD_HEIGHT;  // 280
    private static final float CARD_GAP = 22f;
    private static final float CARD_R   = 14f;

    public CastleSelectScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        bgTexture  = game.manager.get("ui/castle_select_bg.png",         Texture.class);
        cardBurning = game.manager.get("ui/castle_select_card_burning.png", Texture.class);
        cardFrozen  = game.manager.get("ui/castle_select_card_frozen.png",  Texture.class);
        cardShadow  = game.manager.get("ui/castle_select_card_shadow.png",  Texture.class);

        // Layout: three cards centred horizontally
        float totalW = CARD_W * 3f + CARD_GAP * 2f;
        float startX = (Constants.WORLD_WIDTH - totalW) / 2f;
        float cardY  = (Constants.WORLD_HEIGHT - CARD_H) / 2f - 10f; // slight downward offset

        burningRect = new Rectangle(startX,                       cardY, CARD_W, CARD_H);
        frozenRect  = new Rectangle(startX + CARD_W + CARD_GAP,  cardY, CARD_W, CARD_H);
        shadowRect  = new Rectangle(startX + (CARD_W + CARD_GAP) * 2f, cardY, CARD_W, CARD_H);

        float cx = Constants.WORLD_WIDTH / 2f;
        menuRect = new Rectangle(cx - Constants.BTN_MED_W / 2f - Constants.BTN_MED_W / 2f - 10f,
                                 12f,
                                 Constants.BTN_MED_W, Constants.BTN_MED_H);
        shopRect = new Rectangle(cx + 10f,
                                 12f,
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
                        game.setScreen(new MainMenuScreen(game));
                        return true;
                    }
                    return false;
                }

                @Override
                public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                    Vector3 t = new Vector3(screenX, screenY, 0);
                    camera.unproject(t);

                    if (burningRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(new BurningCitadelScreen(game));
                        return true;
                    }
                    if (frozenRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(new FrozenKeepScreen(game));
                        return true;
                    }
                    if (shadowRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(new ShadowFortressScreen(game));
                        return true;
                    }
                    if (menuRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_back.ogg");
                        game.setScreen(new MainMenuScreen(game));
                        return true;
                    }
                    if (shopRect.contains(t.x, t.y)) {
                        playSound("sounds/sfx/sfx_button_click.ogg");
                        game.setScreen(new ShopScreen(game));
                        return true;
                    }
                    return false;
                }
            }, stage));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(26f / 255f, 10f / 255f, 0f, 1f);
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
        layout.setText(game.fontTitle, "SELECT ZONE");
        game.fontTitle.draw(game.batch, "SELECT ZONE",
                (Constants.WORLD_WIDTH - layout.width) / 2f,
                Constants.WORLD_HEIGHT - 14f);
        game.batch.end();

        // Draw cards
        drawCard(burningRect, cardBurning, "BURNING CITADEL",
                 "HARD", BADGE_RED, FIRE_ORANGE);
        drawCard(frozenRect,  cardFrozen,  "FROZEN KEEP",
                 "EASY", BADGE_GREEN, ICE_CYAN);
        drawCard(shadowRect,  cardShadow,  "SHADOW FORTRESS",
                 "MEDIUM", BADGE_YELLOW, SHADOW_PURP);

        // Bottom buttons
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "MAIN MENU",
                menuRect.x, menuRect.y, menuRect.width, menuRect.height);
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "SHOP",
                shopRect.x, shopRect.y, shopRect.width, shopRect.height);

        stage.act(delta);
        stage.draw();
    }

    private void drawCard(Rectangle card, Texture preview,
                          String title, String difficulty,
                          Color badgeColor, Color borderColor) {
        float cx = card.x + card.width  / 2f;

        // Drop shadow
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.4f);
        fillRounded(card.x + 4f, card.y - 4f, card.width, card.height, CARD_R);

        // Card background
        sr.setColor(CARD_BG);
        fillRounded(card.x, card.y, card.width, card.height, CARD_R);
        sr.end();

        // Coloured border
        Gdx.gl.glEnable(GL20.GL_BLEND);
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(borderColor);
        drawRoundedBorder(card.x, card.y, card.width, card.height, CARD_R);
        sr.end();

        // Preview image (top 55% of card)
        float previewH = card.height * 0.55f;
        float previewY = card.y + card.height - previewH;
        game.batch.begin();
        game.batch.draw(preview, card.x + 4f, previewY - 4f,
                        card.width - 8f, previewH);
        game.batch.end();

        // Zone name label
        game.batch.begin();
        game.fontSmall.setColor(Color.WHITE);
        layout.setText(game.fontSmall, title);
        // Wrap if needed — just truncate to fit card width
        float labelX = cx - layout.width / 2f;
        if (labelX < card.x + 4f) labelX = card.x + 4f;
        game.fontSmall.draw(game.batch, title, labelX, previewY - 6f);
        game.batch.end();

        // Difficulty badge
        float badgeW = 70f;
        float badgeH = 22f;
        float badgeX = cx - badgeW / 2f;
        float badgeY = card.y + 8f;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(badgeColor);
        fillRounded(badgeX, badgeY, badgeW, badgeH, badgeH / 2f);
        sr.end();

        game.batch.begin();
        game.fontSmall.setColor(Color.WHITE);
        layout.setText(game.fontSmall, difficulty);
        game.fontSmall.draw(game.batch, difficulty,
                cx - layout.width / 2f,
                badgeY + (badgeH + layout.height) / 2f);
        game.batch.end();
    }

    private void fillRounded(float x, float y, float w, float h, float r) {
        sr.rect(x + r,     y,     w - 2 * r, h);
        sr.rect(x,         y + r, r,         h - 2 * r);
        sr.rect(x + w - r, y + r, r,         h - 2 * r);
        sr.circle(x + r,       y + r,     r, 18);
        sr.circle(x + w - r,   y + r,     r, 18);
        sr.circle(x + r,       y + h - r, r, 18);
        sr.circle(x + w - r,   y + h - r, r, 18);
    }

    private void drawRoundedBorder(float x, float y, float w, float h, float r) {
        // ShapeType.Line rounded rect — approximate with lines + arc
        sr.line(x + r, y,         x + w - r, y);
        sr.line(x + r, y + h,     x + w - r, y + h);
        sr.line(x,     y + r,     x,          y + h - r);
        sr.line(x + w, y + r,     x + w,      y + h - r);
        sr.arc(x + r,       y + r,     r, 180f, 90f, 12);
        sr.arc(x + w - r,   y + r,     r, 270f, 90f, 12);
        sr.arc(x + r,       y + h - r, r,  90f, 90f, 12);
        sr.arc(x + w - r,   y + h - r, r,   0f, 90f, 12);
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
