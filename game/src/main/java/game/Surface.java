/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import java.util.List;

/**
 * Tile rendering, for example animation.frame(new Surface(shapes, batch, font)).
 *
 * @since 0.1
 */
final class Surface implements Canvas {

    /**
     * Tile shapes.
     */
    private final ShapeRenderer shapes;

    /**
     * Text batch.
     */
    private final SpriteBatch batch;

    /**
     * Tile font.
     */
    private final BitmapFont font;

    /**
     * Encapsulates resources created after the graphics context is ready.
     *
     * @param shapes Tile shapes
     * @param batch Text batch
     * @param font Tile font
     */
    Surface(final ShapeRenderer shapes, final SpriteBatch batch, final BitmapFont font) {
        this.shapes = shapes;
        this.batch = batch;
        this.font = font;
    }

    @Override
    public void resize(final int width, final int height) {
        final Matrix4 projection = new Matrix4().setToOrtho(0, 640, 640, 0, 0, 1);
        this.shapes.setProjectionMatrix(projection);
        this.batch.setProjectionMatrix(projection);
        this.font.getData().setScale(1f);
    }

    @Override
    public void accept(final List<Tile> tiles) {
        this.shapes.begin(ShapeRenderer.ShapeType.Filled);
        new Pigment(0).accept(this.shapes::setColor);
        for (int cell = 0; cell < 16; ++cell) {
            this.shapes.rect(16 + cell % 4 * 156, 16 + cell / 4 * 156, 140, 140);
        }
        for (final Tile tile : tiles) {
            new Pigment(tile.value()).accept(this.shapes::setColor);
            this.shapes.rect(tile.left(), tile.top(), tile.size(), tile.size());
        }
        this.shapes.end();
        this.batch.begin();
        for (final Tile tile : tiles) {
            final String text = Integer.toString(tile.value());
            this.font.getData().setScale(1f);
            final GlyphLayout measure = new GlyphLayout(this.font, text);
            this.font.getData().setScale(
                new Scale(tile.size() * 0.8f, tile.size() / 35f).apply(measure.width)
            );
            final GlyphLayout label = new GlyphLayout(this.font, text);
            this.font.setColor(0.08f, 0.14f, 0.12f, 1f);
            if (tile.value() > 2048) {
                this.font.setColor(0.97f, 0.96f, 0.92f, 1f);
            }
            this.font.draw(
                this.batch, label,
                tile.left() + (tile.size() - label.width) / 2,
                tile.top() + (tile.size() - label.height) / 2
            );
        }
        this.batch.end();
    }

    @Override
    public void dispose() {
        this.font.dispose();
        this.batch.dispose();
        this.shapes.dispose();
    }
}
