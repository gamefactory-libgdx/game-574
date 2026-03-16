package com.dragonflap747686.app.screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.dragonflap747686.app.Constants;
import com.dragonflap747686.app.MainGame;

/**
 * Medium zone — Shadow Fortress.
 * Medium scroll speed, medium gap (145 px).
 */
public class ShadowFortressScreen extends BaseGameScreen {

    // Deep purple stone body
    private static final Color TOWER_FILL = new Color(0.30f, 0.16f, 0.50f, 1f);
    // Darker shadow cap
    private static final Color TOWER_CAP  = new Color(0.18f, 0.09f, 0.32f, 1f);

    private final Texture background;

    public ShadowFortressScreen(MainGame game) {
        super(game);
        background = game.manager.get("ui/game_shadow_fortress.png", Texture.class);
    }

    @Override protected Texture getBackground()     { return background; }
    @Override protected Color   getTowerFill()      { return TOWER_FILL; }
    @Override protected Color   getTowerCap()       { return TOWER_CAP; }
    @Override protected float   getScrollSpeed()    { return Constants.TOWER_SCROLL_SPEED_MEDIUM; }
    @Override protected float   getGapWidth()       { return Constants.GAP_WIDTH_MEDIUM; }
    @Override protected float   getSpawnInterval()  { return Constants.TOWER_SPAWN_INTERVAL_MEDIUM; }

    @Override
    protected Runnable getRestartAction() {
        return () -> game.setScreen(new ShadowFortressScreen(game));
    }
}
