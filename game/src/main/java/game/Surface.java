/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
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
        this.font.getData().setScale(2f, -2f);
    }

    @Override
    public void accept(final List<Integer> tiles, final Long score) {
        this.shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int cell = 0; cell < tiles.size(); ++cell) {
            this.shapes.setColor(0.31f, 0.37f, 0.33f, 1f);
            if (tiles.get(cell) > 0) {
                this.shapes.setColor(1f, 0.69f, 0.34f, 1f);
            }
            this.shapes.rect(16 + cell % 4 * 156, 16 + cell / 4 * 156, 140, 140);
        }
        this.shapes.end();
        this.batch.begin();
        this.font.setColor(0.13f, 0.18f, 0.17f, 1f);
        for (int cell = 0; cell < tiles.size(); ++cell) {
            if (tiles.get(cell) > 0) {
                this.font.draw(
                    this.batch, Integer.toString(tiles.get(cell)),
                    32 + cell % 4 * 156, 68 + cell / 4 * 156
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
