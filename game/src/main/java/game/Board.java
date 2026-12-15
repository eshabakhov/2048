/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.List;

/**
 * Interactive game screen, for example new Board(play) passed to libGDX.
 *
 * @since 0.1
 */
final class Board implements ApplicationListener {

    /**
     * Current immutable game snapshot.
     */
    private Play play;

    /**
     * Input state for the current screen.
     */
    private Controls controls;

    /**
     * Graphics resources for the current context.
     */
    private Canvas canvas;

    /**
     * Encapsulates a game prepared for interaction.
     *
     * @param play Initial game
     */
    Board(final Play play) {
        this.play = play;
    }

    @Override
    public void create() {
        this.controls = new Controls(direction -> this.play = this.play.move(direction), 24);
        Gdx.input.setInputProcessor(this.controls);
        for (final int key : List.of(
            Input.Keys.LEFT, Input.Keys.RIGHT, Input.Keys.UP, Input.Keys.DOWN
        )) {
            Gdx.input.setCatchKey(key, true);
        }
        this.canvas = new Surface(new ShapeRenderer(), new SpriteBatch(), new BitmapFont());
    }

    @Override
    public void resize(final int width, final int height) {
        this.canvas.resize(width, height);
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.13f, 0.18f, 0.17f, 1f);
        this.play.display(this.canvas);
    }

    @Override
    public void pause() {
        this.controls.run();
    }

    @Override
    public void resume() {
        this.controls.run();
    }

    @Override
    public void dispose() {
        this.canvas.dispose();
    }
}
