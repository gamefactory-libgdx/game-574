package com.dragonflap747686.app;

public class Constants {

    // World dimensions (landscape)
    public static final float WORLD_WIDTH  = 854f;
    public static final float WORLD_HEIGHT = 480f;

    // Dragon / player
    public static final float DRAGON_WIDTH        = 64f;
    public static final float DRAGON_HEIGHT       = 64f;
    public static final float DRAGON_START_X      = 150f;
    public static final float DRAGON_START_Y      = WORLD_HEIGHT / 2f;
    public static final float GRAVITY             = -900f;
    public static final float FLAP_THRUST         = 1800f;   // 2× |gravity| — used by hold mechanics
    public static final float FLAP_IMPULSE        = 350f;    // velocity set on each tap (flappy bird)
    public static final float MAX_FALL_SPEED      = -700f;

    // Tower / pillar obstacles
    public static final float TOWER_WIDTH                    = 60f;
    public static final float TOWER_SCROLL_SPEED_EASY        = 160f;   // Frozen Keep
    public static final float TOWER_SCROLL_SPEED_MEDIUM      = 210f;   // Shadow Fortress
    public static final float TOWER_SCROLL_SPEED_HARD        = 270f;   // Burning Citadel
    public static final float TOWER_SPAWN_INTERVAL_EASY      = 2.8f;
    public static final float TOWER_SPAWN_INTERVAL_MEDIUM    = 2.4f;
    public static final float TOWER_SPAWN_INTERVAL_HARD      = 2.0f;
    public static final float GAP_WIDTH_EASY                 = 180f;
    public static final float GAP_WIDTH_MEDIUM               = 145f;
    public static final float GAP_WIDTH_HARD                 = 110f;

    // Distance / score
    public static final float DISTANCE_SCALE = 0.05f; // pixels → metres
    public static final int   GEM_SCORE_VALUE = 10;

    // Gem collectible
    public static final float GEM_WIDTH  = 32f;
    public static final float GEM_HEIGHT = 32f;
    public static final float GEM_SPAWN_CHANCE = 0.3f; // 30% chance per tower pair

    // UI sizes
    public static final float BTN_WIDE_W  = 240f;
    public static final float BTN_WIDE_H  = 70f;
    public static final float BTN_MED_W   = 200f;
    public static final float BTN_MED_H   = 60f;
    public static final float BTN_ROUND_W = 60f;
    public static final float BTN_ROUND_H = 60f;

    // Font sizes
    public static final int FONT_SIZE_TITLE  = 48;
    public static final int FONT_SIZE_BODY   = 28;
    public static final int FONT_SIZE_SMALL  = 20;
    public static final int FONT_SIZE_HUGE   = 72;
    public static final int FONT_SIZE_HUD    = 36;

    // HUD padding
    public static final float HUD_PADDING = 16f;

    // Castle select card sizes
    public static final float CARD_WIDTH  = 240f;
    public static final float CARD_HEIGHT = 280f;

    // Game Over panel
    public static final float PANEL_WIDTH  = 380f;
    public static final float PANEL_HEIGHT = 320f;

    // Shop skin prices
    public static final int SKIN_FROST_DRAKE_PRICE  = 100;
    public static final int SKIN_SHADOW_WYRM_PRICE  = 150;

    // Shop power-up prices
    public static final int POWERUP_SHIELD_PRICE   = 20;
    public static final int POWERUP_MAGNET_PRICE   = 30;
    public static final int POWERUP_2X_SCORE_PRICE = 50;

    // Power-up durations (seconds)
    public static final float SHIELD_DURATION   = 5f;
    public static final float MAGNET_DURATION   = 10f;
    public static final float MAGNET_RADIUS     = 120f;

    // Music volume
    public static final float MUSIC_VOLUME = 0.7f;

    // SharedPreferences keys
    public static final String PREF_FILE         = "DragonFlapPrefs";
    public static final String PREF_HIGH_SCORE   = "highScore";
    public static final String PREF_GEM_BALANCE  = "gemBalance";
    public static final String PREF_MUSIC        = "musicEnabled";
    public static final String PREF_SFX          = "sfxEnabled";
    public static final String PREF_SKIN         = "selectedSkin";
    public static final String PREF_SHIELD       = "hasShield";
    public static final String PREF_MAGNET       = "hasMagnet";
    public static final String PREF_2X_SCORE     = "has2xScore";

    // Leaderboard
    public static final int LEADERBOARD_SIZE = 10;
    public static final String PREF_LB_NAME_PREFIX  = "lb_name_";
    public static final String PREF_LB_SCORE_PREFIX = "lb_score_";
}
