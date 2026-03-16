package com.dragonflap747686.app.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.dragonflap747686.app.Constants;
import com.dragonflap747686.app.MainGame;

/**
 * Easy zone — Frozen Keep.
 * Slowest scroll speed, widest gap (180 px).
 */
public class FrozenKeepScreen extends BaseGameScreen {

    // Ice-cyan tower body
    private static final Color TOWER_FILL = new Color(0.22f, 0.72f, 0.82f, 1f);
    // Darker icy cap
    private static final Color TOWER_CAP  = new Color(0.14f, 0.48f, 0.58f, 1f);

    private final Texture background;

    public FrozenKeepScreen(MainGame game) {
        super(game);
        background = game.manager.get("ui/game_frozen_keep.png", Texture.class);
    }

    @Override protected Texture getBackground()     { return background; }
    @Override protected Color   getTowerFill()      { return TOWER_FILL; }
    @Override protected Color   getTowerCap()       { return TOWER_CAP; }
    @Override protected float   getScrollSpeed()    { return Constants.TOWER_SCROLL_SPEED_EASY; }
    @Override protected float   getGapWidth()       { return Constants.GAP_WIDTH_EASY; }
    @Override protected float   getSpawnInterval()  { return Constants.TOWER_SPAWN_INTERVAL_EASY; }

    @Override
    protected Runnable getRestartAction() {
        return () -> game.setScreen(new FrozenKeepScreen(game));
    }
}
