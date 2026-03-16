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

/**
 * Shop screen — two sections:
 *   1. Power-ups: Shield (20g), Coin Magnet (30g), 2× Score (50g)
 *   2. Dragon Skins: Ember Dragon (free), Frost Drake (100g), Shadow Wyrm (150g)
 *
 * Gem balance loaded from SharedPreferences and updated immediately on purchase.
 */
public class ShopScreen extends ScreenAdapter {

    private final MainGame          game;
    private final OrthographicCamera camera;
    private final StretchViewport   viewport;
    private final Stage             stage;
    private final ShapeRenderer     sr;
    private final GlyphLayout       layout = new GlyphLayout();

    private final Texture bgTexture;
    private final Texture dragonTex;
    private final Texture gemTex;

    // Button rectangles — power-ups
    private final Rectangle buyShieldRect;
    private final Rectangle buyMagnetRect;
    private final Rectangle buy2xRect;

    // Button rectangles — skins
    private final Rectangle skinEmberRect;
    private final Rectangle skinFrostRect;
    private final Rectangle skinShadowRect;

    // Nav
    private final Rectangle menuRect;

    // Mutable state
    private int  gemBalance;
    private int  selectedSkin;
    private boolean hasShield;
    private boolean hasMagnet;
    private boolean has2xScore;

    // Feedback message (shown briefly after a purchase)
    private String feedbackMsg  = "";
    private float  feedbackTimer = 0f;
    private static final float FEEDBACK_DURATION = 1.5f;

    // Colours
    private static final Color SECTION_BG   = new Color(0.14f, 0.06f, 0.0f, 0.85f);
    private static final Color ACCENT       = new Color(229f / 255f, 57f / 255f, 53f / 255f, 1f);
    private static final Color GOLD_COLOR   = new Color(1f, 215f / 255f, 0f, 1f);
    private static final Color SELECTED_BDR = new Color(1f, 111f / 255f, 0f, 1f);
    private static final Color OWNED_BDR    = new Color(0.3f, 0.9f, 0.3f, 1f);
    private static final Color LOCKED_BDR   = new Color(0.5f, 0.5f, 0.5f, 1f);

    // Layout constants
    private static final float ITEM_W   = 200f;
    private static final float ITEM_H   = 100f;
    private static final float ITEM_GAP = 20f;
    private static final float ITEM_R   = 10f;
    private static final float SKIN_W   = 180f;
    private static final float SKIN_H   = 100f;

    public ShopScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        bgTexture = game.manager.get("ui/shop_bg.png",         Texture.class);
        dragonTex = game.manager.get("ui/dragon_sprite_idle.png", Texture.class);
        gemTex    = game.manager.get("ui/gem_collectible.png", Texture.class);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
        gemBalance   = prefs.getInteger(Constants.PREF_GEM_BALANCE, 0);
        selectedSkin = prefs.getInteger(Constants.PREF_SKIN,        0);
        hasShield    = prefs.getBoolean(Constants.PREF_SHIELD,   false);
        hasMagnet    = prefs.getBoolean(Constants.PREF_MAGNET,   false);
        has2xScore   = prefs.getBoolean(Constants.PREF_2X_SCORE, false);

        // ---- Power-up row layout (centred) ----
        float puTotalW  = ITEM_W * 3f + ITEM_GAP * 2f;
        float puStartX  = (Constants.WORLD_WIDTH - puTotalW) / 2f;
        float puY       = 260f;

        buyShieldRect = new Rectangle(puStartX,                        puY, ITEM_W, ITEM_H);
        buyMagnetRect = new Rectangle(puStartX + ITEM_W + ITEM_GAP,    puY, ITEM_W, ITEM_H);
        buy2xRect     = new Rectangle(puStartX + (ITEM_W + ITEM_GAP) * 2f, puY, ITEM_W, ITEM_H);

        // ---- Skin row layout ----
        float skTotalW  = SKIN_W * 3f + ITEM_GAP * 2f;
        float skStartX  = (Constants.WORLD_WIDTH - skTotalW) / 2f;
        float skY       = 130f;

        skinEmberRect  = new Rectangle(skStartX,                        skY, SKIN_W, SKIN_H);
        skinFrostRect  = new Rectangle(skStartX + SKIN_W + ITEM_GAP,    skY, SKIN_W, SKIN_H);
        skinShadowRect = new Rectangle(skStartX + (SKIN_W + ITEM_GAP) * 2f, skY, SKIN_W, SKIN_H);

        // Nav
        menuRect = new Rectangle(Constants.WORLD_WIDTH / 2f - Constants.BTN_MED_W / 2f, 16f,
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

                    if (buyShieldRect.contains(t.x, t.y)) {
                        tryBuyPowerUp(Constants.POWERUP_SHIELD_PRICE, "SHIELD", 1);
                        return true;
                    }
                    if (buyMagnetRect.contains(t.x, t.y)) {
                        tryBuyPowerUp(Constants.POWERUP_MAGNET_PRICE, "MAGNET", 2);
                        return true;
                    }
                    if (buy2xRect.contains(t.x, t.y)) {
                        tryBuyPowerUp(Constants.POWERUP_2X_SCORE_PRICE, "2X SCORE", 3);
                        return true;
                    }
                    if (skinEmberRect.contains(t.x, t.y)) {
                        selectSkin(0);
                        return true;
                    }
                    if (skinFrostRect.contains(t.x, t.y)) {
                        tryBuySkin(1, Constants.SKIN_FROST_DRAKE_PRICE, "FROST DRAKE");
                        return true;
                    }
                    if (skinShadowRect.contains(t.x, t.y)) {
                        tryBuySkin(2, Constants.SKIN_SHADOW_WYRM_PRICE, "SHADOW WYRM");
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

    // ---------------------------------------------------------------- logic --

    /**
     * power: 1=shield, 2=magnet, 3=2x
     */
    private void tryBuyPowerUp(int price, String name, int power) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
        // Already owned for this run — just confirm
        boolean alreadyOwned =
            (power == 1 && hasShield)  ||
            (power == 2 && hasMagnet)  ||
            (power == 3 && has2xScore);

        if (alreadyOwned) {
            showFeedback("Already owned!");
            return;
        }
        if (gemBalance < price) {
            showFeedback("Need " + price + " gems!");
            playSound("sounds/sfx/sfx_hit.ogg");
            return;
        }
        gemBalance -= price;
        prefs.putInteger(Constants.PREF_GEM_BALANCE, gemBalance);
        if (power == 1) { hasShield  = true; prefs.putBoolean(Constants.PREF_SHIELD,   true); }
        if (power == 2) { hasMagnet  = true; prefs.putBoolean(Constants.PREF_MAGNET,   true); }
        if (power == 3) { has2xScore = true; prefs.putBoolean(Constants.PREF_2X_SCORE, true); }
        prefs.flush();
        showFeedback(name + " equipped!");
        playSound("sounds/sfx/sfx_power_up.ogg");
    }

    private void tryBuySkin(int skinIndex, int price, String name) {
        // Check if already unlocked (stored in prefs as max unlocked skin)
        Preferences prefs   = Gdx.app.getPreferences(Constants.PREF_FILE);
        int maxUnlocked     = prefs.getInteger("maxUnlockedSkin", 0);

        if (skinIndex <= maxUnlocked) {
            // Already owned — just select
            selectSkin(skinIndex);
            return;
        }
        if (gemBalance < price) {
            showFeedback("Need " + price + " gems!");
            playSound("sounds/sfx/sfx_hit.ogg");
            return;
        }
        gemBalance -= price;
        prefs.putInteger(Constants.PREF_GEM_BALANCE, gemBalance);
        if (skinIndex > maxUnlocked) {
            prefs.putInteger("maxUnlockedSkin", skinIndex);
        }
        prefs.flush();
        selectSkin(skinIndex);
        showFeedback(name + " unlocked!");
        playSound("sounds/sfx/sfx_level_complete.ogg");
    }

    private void selectSkin(int index) {
        selectedSkin = index;
        Preferences prefs = Gdx.app.getPreferences(Constants.PREF_FILE);
        prefs.putInteger(Constants.PREF_SKIN, index);
        prefs.flush();
        showFeedback("Skin selected!");
        playSound("sounds/sfx/sfx_button_click.ogg");
    }

    private void showFeedback(String msg) {
        feedbackMsg   = msg;
        feedbackTimer = FEEDBACK_DURATION;
    }

    // ---------------------------------------------------------------- render --

    @Override
    public void render(float delta) {
        feedbackTimer = Math.max(0f, feedbackTimer - delta);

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
        layout.setText(game.fontTitle, "SHOP");
        game.fontTitle.draw(game.batch, "SHOP",
                (Constants.WORLD_WIDTH - layout.width) / 2f,
                Constants.WORLD_HEIGHT - 10f);
        game.batch.end();

        // Gem balance (top right)
        drawGemBalance();

        // Section headers
        game.batch.begin();
        game.fontSmall.setColor(GOLD_COLOR);
        game.fontSmall.draw(game.batch, "POWER-UPS",
                40f, buyShieldRect.y + ITEM_H + 24f);
        game.fontSmall.draw(game.batch, "DRAGON SKINS",
                40f, skinEmberRect.y + SKIN_H + 24f);
        game.batch.end();

        // Power-up items
        drawPowerUpItem(buyShieldRect,  "SHIELD",
                "5s invincibility", Constants.POWERUP_SHIELD_PRICE,   hasShield,
                new Color(0.3f, 0.9f, 1f, 1f));
        drawPowerUpItem(buyMagnetRect,  "MAGNET",
                "Auto-collect 10s",  Constants.POWERUP_MAGNET_PRICE,   hasMagnet,
                new Color(1f, 0.8f, 0f, 1f));
        drawPowerUpItem(buy2xRect,      "2X SCORE",
                "Double points 60s", Constants.POWERUP_2X_SCORE_PRICE, has2xScore,
                SELECTED_BDR);

        // Skin items
        Preferences prefs    = Gdx.app.getPreferences(Constants.PREF_FILE);
        int maxUnlocked      = prefs.getInteger("maxUnlockedSkin", 0);
        drawSkinItem(skinEmberRect,  0, "EMBER",   "Free",
                     Color.WHITE,                    selectedSkin == 0, true);
        drawSkinItem(skinFrostRect,  1, "FROST",   Constants.SKIN_FROST_DRAKE_PRICE + "g",
                     new Color(0.3f, 0.9f, 1f, 1f), selectedSkin == 1, maxUnlocked >= 1);
        drawSkinItem(skinShadowRect, 2, "SHADOW",  Constants.SKIN_SHADOW_WYRM_PRICE + "g",
                     new Color(0.7f, 0.3f, 1f, 1f), selectedSkin == 2, maxUnlocked >= 2);

        // Main Menu button
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "MAIN MENU",
                menuRect.x, menuRect.y, menuRect.width, menuRect.height);

        // Feedback toast
        if (feedbackTimer > 0f) {
            float alpha = Math.min(1f, feedbackTimer / 0.3f);
            game.batch.begin();
            game.fontBody.setColor(1f, 1f, 1f, alpha);
            layout.setText(game.fontBody, feedbackMsg);
            game.fontBody.draw(game.batch, feedbackMsg,
                    (Constants.WORLD_WIDTH - layout.width) / 2f,
                    Constants.WORLD_HEIGHT / 2f + 20f);
            game.batch.end();
        }

        stage.act(delta);
        stage.draw();
    }

    private void drawGemBalance() {
        float gemX = Constants.WORLD_WIDTH - 120f;
        float gemY = Constants.WORLD_HEIGHT - 10f - Constants.GEM_HEIGHT;

        game.batch.begin();
        game.batch.setColor(Color.WHITE);
        game.batch.draw(gemTex, gemX, gemY, Constants.GEM_WIDTH, Constants.GEM_HEIGHT);

        game.fontBody.setColor(GOLD_COLOR);
        layout.setText(game.fontBody, String.valueOf(gemBalance));
        game.fontBody.draw(game.batch, String.valueOf(gemBalance),
                gemX + Constants.GEM_WIDTH + 6f,
                Constants.WORLD_HEIGHT - 10f);
        game.batch.end();
    }

    private void drawPowerUpItem(Rectangle rect, String name, String desc,
                                  int price, boolean owned, Color accentColor) {
        // Item card background
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(SECTION_BG);
        fillRounded(rect.x, rect.y, rect.width, rect.height, ITEM_R);
        sr.end();

        // Border
        Gdx.gl.glEnable(GL20.GL_BLEND);
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(owned ? OWNED_BDR : accentColor);
        drawRoundedBorder(rect.x, rect.y, rect.width, rect.height, ITEM_R);
        sr.end();

        // Text
        game.batch.begin();
        game.fontBody.setColor(accentColor);
        layout.setText(game.fontBody, name);
        game.fontBody.draw(game.batch, name,
                rect.x + (rect.width - layout.width) / 2f,
                rect.y + rect.height - 10f);

        game.fontSmall.setColor(0.8f, 0.8f, 0.8f, 1f);
        layout.setText(game.fontSmall, desc);
        game.fontSmall.draw(game.batch, desc,
                rect.x + (rect.width - layout.width) / 2f,
                rect.y + rect.height - 38f);

        // Price / owned badge
        String priceLabel = owned ? "EQUIPPED" : price + " gems";
        game.fontSmall.setColor(owned ? OWNED_BDR : GOLD_COLOR);
        layout.setText(game.fontSmall, priceLabel);
        game.fontSmall.draw(game.batch, priceLabel,
                rect.x + (rect.width - layout.width) / 2f,
                rect.y + 22f);
        game.batch.end();
    }

    private void drawSkinItem(Rectangle rect, int skinIndex, String name, String priceLabel,
                               Color tint, boolean selected, boolean unlocked) {
        // Background
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(SECTION_BG);
        fillRounded(rect.x, rect.y, rect.width, rect.height, ITEM_R);
        sr.end();

        // Border
        Color bdrColor = selected ? SELECTED_BDR : (unlocked ? OWNED_BDR : LOCKED_BDR);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(bdrColor);
        drawRoundedBorder(rect.x, rect.y, rect.width, rect.height, ITEM_R);
        sr.end();

        // Dragon preview (tinted)
        float iconSize = 48f;
        float iconX    = rect.x + (rect.width - iconSize) / 2f;
        float iconY    = rect.y + rect.height - iconSize - 8f;
        game.batch.begin();
        if (unlocked) {
            game.batch.setColor(tint);
        } else {
            game.batch.setColor(0.3f, 0.3f, 0.3f, 1f); // greyed out
        }
        game.batch.draw(dragonTex, iconX, iconY, iconSize, iconSize);
        game.batch.setColor(Color.WHITE);

        // Skin name
        game.fontSmall.setColor(unlocked ? Color.WHITE : new Color(0.5f, 0.5f, 0.5f, 1f));
        layout.setText(game.fontSmall, name);
        game.fontSmall.draw(game.batch, name,
                rect.x + (rect.width - layout.width) / 2f,
                rect.y + 42f);

        // Price / status
        String statusLabel = selected ? "EQUIPPED" : (unlocked ? "SELECT" : priceLabel);
        game.fontSmall.setColor(selected ? SELECTED_BDR : (unlocked ? OWNED_BDR : GOLD_COLOR));
        layout.setText(game.fontSmall, statusLabel);
        game.fontSmall.draw(game.batch, statusLabel,
                rect.x + (rect.width - layout.width) / 2f,
                rect.y + 20f);
        game.batch.end();
    }

    private void fillRounded(float x, float y, float w, float h, float r) {
        sr.rect(x + r,     y,     w - 2 * r, h);
        sr.rect(x,         y + r, r,         h - 2 * r);
        sr.rect(x + w - r, y + r, r,         h - 2 * r);
        sr.circle(x + r,       y + r,     r, 16);
        sr.circle(x + w - r,   y + r,     r, 16);
        sr.circle(x + r,       y + h - r, r, 16);
        sr.circle(x + w - r,   y + h - r, r, 16);
    }

    private void drawRoundedBorder(float x, float y, float w, float h, float r) {
        sr.line(x + r, y,     x + w - r, y);
        sr.line(x + r, y + h, x + w - r, y + h);
        sr.line(x,     y + r, x,         y + h - r);
        sr.line(x + w, y + r, x + w,     y + h - r);
        sr.arc(x + r,       y + r,     r, 180f, 90f, 10);
        sr.arc(x + w - r,   y + r,     r, 270f, 90f, 10);
        sr.arc(x + r,       y + h - r, r,  90f, 90f, 10);
        sr.arc(x + w - r,   y + h - r, r,   0f, 90f, 10);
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
