package com.dragonflap747686.app;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.dragonflap747686.app.screens.MainMenuScreen;

public class MainGame extends Game {

    public SpriteBatch  batch;
    public AssetManager manager;

    // Shared fonts — generated once, used by all screens
    public BitmapFont fontBody;
    public BitmapFont fontTitle;
    public BitmapFont fontSmall;
    public BitmapFont fontHuge;
    public BitmapFont fontHud;

    // Audio state
    public boolean musicEnabled = true;
    public boolean sfxEnabled   = true;
    public Music   currentMusic = null;

    @Override
    public void create() {
        batch   = new SpriteBatch();
        manager = new AssetManager();

        // Generate fonts before loading other assets
        generateFonts();

        // Queue all game assets
        queueAssets();
        manager.finishLoading();

        setScreen(new MainMenuScreen(this));
    }

    // ------------------------------------------------------------------ fonts

    private void generateFonts() {
        FreeTypeFontGenerator bodyGen  = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Bold.ttf"));
        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Poppins-Bold.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();

        p.size  = Constants.FONT_SIZE_BODY;
        fontBody = bodyGen.generateFont(p);

        p.size  = Constants.FONT_SIZE_SMALL;
        fontSmall = bodyGen.generateFont(p);

        p.size  = Constants.FONT_SIZE_TITLE;
        fontTitle = titleGen.generateFont(p);

        p.size  = Constants.FONT_SIZE_HUGE;
        fontHuge = titleGen.generateFont(p);

        p.size  = Constants.FONT_SIZE_HUD;
        fontHud = titleGen.generateFont(p);

        bodyGen.dispose();
        titleGen.dispose();
    }

    // --------------------------------------------------------------- assets

    private void queueAssets() {
        // Backgrounds
        manager.load("ui/main_menu_bg.png",            Texture.class);
        manager.load("ui/castle_select_bg.png",        Texture.class);
        manager.load("ui/game_burning_citadel.png",    Texture.class);
        manager.load("ui/game_frozen_keep.png",        Texture.class);
        manager.load("ui/game_shadow_fortress.png",    Texture.class);
        manager.load("ui/game_over_panel.png",         Texture.class);
        manager.load("ui/leaderboard_bg.png",          Texture.class);
        manager.load("ui/shop_bg.png",                 Texture.class);
        manager.load("ui/settings_bg.png",             Texture.class);

        // Castle-select cards
        manager.load("ui/castle_select_card_burning.png", Texture.class);
        manager.load("ui/castle_select_card_frozen.png",  Texture.class);
        manager.load("ui/castle_select_card_shadow.png",  Texture.class);

        // Dragon sprites
        manager.load("ui/dragon_sprite_idle.png",         Texture.class);

        // Collectible
        manager.load("ui/gem_collectible.png",            Texture.class);

        // Buttons
        manager.load("sprites/ui/button_blue.png",         Texture.class);
        manager.load("sprites/ui/button_blue_pressed.png", Texture.class);
        manager.load("sprites/ui/button_grey.png",         Texture.class);
        manager.load("sprites/ui/button_grey_pressed.png", Texture.class);
        manager.load("sprites/ui/button_green.png",        Texture.class);
        manager.load("sprites/ui/button_green_pressed.png",Texture.class);
        manager.load("sprites/ui/button_red.png",          Texture.class);
        manager.load("sprites/ui/button_red_pressed.png",  Texture.class);
        manager.load("sprites/ui/button_yellow.png",       Texture.class);
        manager.load("sprites/ui/button_yellow_pressed.png",Texture.class);

        // HUD icons
        manager.load("sprites/ui/icon_settings.png",      Texture.class);
        manager.load("sprites/ui/icon_trophy.png",        Texture.class);
        manager.load("sprites/ui/icon_close.png",         Texture.class);

        // Music
        manager.load("sounds/music/music_menu.ogg",      Music.class);
        manager.load("sounds/music/music_gameplay.ogg",  Music.class);
        manager.load("sounds/music/music_game_over.ogg", Music.class);

        // SFX
        manager.load("sounds/sfx/sfx_button_click.ogg",   Sound.class);
        manager.load("sounds/sfx/sfx_button_back.ogg",    Sound.class);
        manager.load("sounds/sfx/sfx_toggle.ogg",         Sound.class);
        manager.load("sounds/sfx/sfx_coin.ogg",           Sound.class);
        manager.load("sounds/sfx/sfx_jump.ogg",           Sound.class);
        manager.load("sounds/sfx/sfx_hit.ogg",            Sound.class);
        manager.load("sounds/sfx/sfx_game_over.ogg",      Sound.class);
        manager.load("sounds/sfx/sfx_level_complete.ogg", Sound.class);
        manager.load("sounds/sfx/sfx_power_up.ogg",       Sound.class);
        manager.load("sounds/sfx/sfx_shoot.ogg",          Sound.class);
    }

    // -------------------------------------------------------------- music API

    /** Start looping track — does NOT restart if already playing. */
    public void playMusic(String path) {
        Music requested = manager.get(path, Music.class);
        if (requested == currentMusic && currentMusic.isPlaying()) return;
        if (currentMusic != null) currentMusic.stop();
        currentMusic = requested;
        currentMusic.setLooping(true);
        currentMusic.setVolume(Constants.MUSIC_VOLUME);
        if (musicEnabled) currentMusic.play();
    }

    /** Play track once (game-over jingle — must NOT loop). */
    public void playMusicOnce(String path) {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = manager.get(path, Music.class);
        currentMusic.setLooping(false);
        currentMusic.setVolume(Constants.MUSIC_VOLUME);
        if (musicEnabled) currentMusic.play();
    }

    // ---------------------------------------------------------------- dispose

    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        manager.dispose();
        fontBody.dispose();
        fontTitle.dispose();
        fontSmall.dispose();
        fontHuge.dispose();
        fontHud.dispose();
    }
}
