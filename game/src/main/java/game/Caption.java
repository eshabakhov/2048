/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import java.util.function.Function;

/**
 * Fits a tile label and selects its contrast, for example new Caption(font).apply(tile).
 *
 * @since 0.1
 */
final class Caption implements Function<Tile, GlyphLayout> {

    /**
     * Shared tile font.
     */
    private final BitmapFont font;

    /**
     * Encapsulates the font used for measuring and laying out digits.
     *
     * @param font Tile font
     */
    Caption(final BitmapFont font) {
        this.font = font;
    }

    @Override
    public GlyphLayout apply(final Tile tile) {
        final String text = Integer.toString(tile.value());
        this.font.getData().setScale(1f);
        final GlyphLayout measure = new GlyphLayout(this.font, text);
        this.font.getData().setScale(
            new Scale(tile.size() * 0.8f, tile.size() * 0.32f / measure.height)
                .apply(measure.width)
        );
        this.font.setColor(0.08f, 0.14f, 0.12f, 1f);
        if (tile.value() > 2048) {
            this.font.setColor(0.97f, 0.96f, 0.92f, 1f);
        }
        return new GlyphLayout(this.font, text);
    }
}
