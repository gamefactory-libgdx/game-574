package com.dragonflap747686.app.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.dragonflap747686.app.Constants;
import com.dragonflap747686.app.MainGame;

/**
 * Hard zone — Burning Citadel.
 * Fastest scroll speed, narrowest gap (110 px).
 */
public class BurningCitadelScreen extends BaseGameScreen {

    // Fire-red tower body
    private static final Color TOWER_FILL = new Color(0.75f, 0.12f, 0.08f, 1f);
    // Darker brick cap
    private static final Color TOWER_CAP  = new Color(0.50f, 0.07f, 0.04f, 1f);

    private final Texture background;

    public BurningCitadelScreen(MainGame game) {
        super(game);
        background = game.manager.get("ui/game_burning_citadel.png", Texture.class);
    }

    @Override protected Texture getBackground()     { return background; }
    @Override protected Color   getTowerFill()      { return TOWER_FILL; }
    @Override protected Color   getTowerCap()       { return TOWER_CAP; }
    @Override protected float   getScrollSpeed()    { return Constants.TOWER_SCROLL_SPEED_HARD; }
    @Override protected float   getGapWidth()       { return Constants.GAP_WIDTH_HARD; }
    @Override protected float   getSpawnInterval()  { return Constants.TOWER_SPAWN_INTERVAL_HARD; }

    @Override
    protected Runnable getRestartAction() {
        return () -> game.setScreen(new BurningCitadelScreen(game));
    }
}
