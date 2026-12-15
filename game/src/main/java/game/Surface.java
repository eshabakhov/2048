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
 * Basic tile rendering, for example play.display(new Surface(shapes, batch, font)).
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
    public void accept(final List<Integer> tiles, final Long score) {
        this.shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int cell = 0; cell < tiles.size(); ++cell) {
            new Pigment(tiles.get(cell)).accept(this.shapes::setColor);
            this.shapes.rect(16 + cell % 4 * 156, 16 + cell / 4 * 156, 140, 140);
        }
        this.shapes.end();
        this.batch.begin();
        for (int cell = 0; cell < tiles.size(); ++cell) {
            if (tiles.get(cell) > 0) {
                final String text = Integer.toString(tiles.get(cell));
                this.font.getData().setScale(1f);
                final GlyphLayout measure = new GlyphLayout(this.font, text);
                this.font.getData().setScale(new Scale(112, 4).apply(measure.width));
                final GlyphLayout label = new GlyphLayout(this.font, text);
                this.font.setColor(0.08f, 0.14f, 0.12f, 1f);
                if (tiles.get(cell) > 2048) {
                    this.font.setColor(0.97f, 0.96f, 0.92f, 1f);
                }
                this.font.draw(
                    this.batch, label,
                    16 + cell % 4 * 156 + (140 - label.width) / 2,
                    16 + cell / 4 * 156 + (140 - label.height) / 2
                );
            }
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
