/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * Draws an interactive board. Pass a new Board to the web application at startup.
 *
 * @since 0.1
 */
final class Board implements ApplicationListener {

    /**
     * Marker radius in board coordinates.
     */
    private final int radius = 19;

    /**
     * Current center of the marker.
     */
    private Point position = new Position(320, 320);

    /**
     * Drawing resources for the current graphics context.
     */
    private ShapeRenderer shapes;

    @Override
    public void create() {
        this.shapes = new ShapeRenderer();
    }

    @Override
    public void resize(final int width, final int height) {
        this.shapes.setProjectionMatrix(new Matrix4().setToOrtho(0, width, height, 0, 0, 1));
    }

    @Override
    public void render() {
        final int width = Gdx.graphics.getWidth();
        final int height = Gdx.graphics.getHeight();
        if (Gdx.input.justTouched()) {
            this.position = new Position(Gdx.input.getX(), Gdx.input.getY()).confine(
                width, height, this.radius
            );
        }
        ScreenUtils.clear(0.13f, 0.18f, 0.17f, 1f);
        this.shapes.begin(ShapeRenderer.ShapeType.Filled);
        this.shapes.setColor(0.31f, 0.37f, 0.33f, 1f);
        for (int col = 16; col < width; col += 32) {
            for (int row = 16; row < height; row += 32) {
                this.shapes.rect(col - 1, row - 1, 2, 2);
            }
        }
        this.shapes.setColor(1f, 0.69f, 0.34f, 1f);
        this.position.draw(
            (column, row) -> this.shapes.circle(column, row, this.radius, 48)
        );
        this.shapes.end();
    }

    @Override
    @SuppressWarnings("PMD.UncommentedEmptyMethodBody")
    public void pause() {
    }

    @Override
    @SuppressWarnings("PMD.UncommentedEmptyMethodBody")
    public void resume() {
    }

    @Override
    public void dispose() {
        this.shapes.dispose();
    }
}
