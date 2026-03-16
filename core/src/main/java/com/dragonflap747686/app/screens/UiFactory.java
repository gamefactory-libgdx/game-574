package com.dragonflap747686.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/** Shared button-drawing utility. ShapeRenderer and SpriteBatch must NOT be in begin state when called. */
public final class UiFactory {

    // #FF6F00
    private static final Color PRIMARY = new Color(255f/255f, 111f/255f,   0f/255f, 1f);
    // black at 40% alpha for drop shadow
    private static final Color SHADOW  = new Color(0f, 0f, 0f, 0.4f);

    private static final GlyphLayout LAYOUT = new GlyphLayout();

    private UiFactory() {}

    /**
     * Draw a rounded button: drop shadow (offset +3,-3), primary fill, centred white label.
     * ShapeRenderer and SpriteBatch must be idle (not begun) when this method is called.
     */
    public static void drawButton(ShapeRenderer sr, SpriteBatch batch, BitmapFont font,
                                   String label, float x, float y, float w, float h) {
        float r = h * 0.35f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(SHADOW);
        fillRounded(sr, x + 3, y - 3, w, h, r);
        sr.setColor(PRIMARY);
        fillRounded(sr, x, y, w, h, r);
        sr.end();

        LAYOUT.setText(font, label);
        float tx = x + (w - LAYOUT.width)  * 0.5f;
        float ty = y + (h + LAYOUT.height) * 0.5f;
        font.setColor(Color.WHITE);
        batch.begin();
        font.draw(batch, label, tx, ty);
        batch.end();
    }

    /** Filled rounded rectangle using rect + corner circles. */
    private static void fillRounded(ShapeRenderer sr, float x, float y, float w, float h, float r) {
        sr.rect(x + r,         y,         w - 2 * r, h);
        sr.rect(x,             y + r,     r,         h - 2 * r);
        sr.rect(x + w - r,     y + r,     r,         h - 2 * r);
        sr.circle(x + r,       y + r,         r, 20);
        sr.circle(x + w - r,   y + r,         r, 20);
        sr.circle(x + r,       y + h - r,     r, 20);
        sr.circle(x + w - r,   y + h - r,     r, 20);
    }
}
