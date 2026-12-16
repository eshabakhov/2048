/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.List;

/**
 * Interactive game screen, for example new Board(play) passed to libGDX.
 *
 * @since 0.1
 */
final class Board implements ApplicationListener, Runnable {

    /**
     * Current immutable game snapshot.
     */
    private final Animation match;

    /**
     * Input state for the current screen.
     */
    private final Controls controls;

    /**
     * Graphics resources for the current context.
     */
    private Canvas canvas;

    /**
     * First-frame readiness notification.
     */
    private Runnable ready;

    /**
     * Encapsulates a game prepared for interaction.
     *
     * @param match Initial session
     */
    Board(final Animation match) {
        this(match, () -> { });
    }

    /**
     * Encapsulates a game and its first interactive frame notification.
     *
     * @param match Initial session
     * @param ready First interactive frame notification
     */
    Board(final Animation match, final Runnable ready) {
        this.match = match;
        this.controls = new Controls(
            match, () -> Math.max(1, Math.round(24f * Gdx.graphics.getWidth() / 640f))
        );
        this.ready = ready;
    }

    @Override
    public void create() {
        Gdx.input.setInputProcessor(this.controls);
        for (final int key : List.of(
            Input.Keys.LEFT, Input.Keys.RIGHT, Input.Keys.UP, Input.Keys.DOWN
        )) {
            Gdx.input.setCatchKey(key, true);
        }
        this.canvas = new Surface(
            new ShapeRenderer(),
            new SpriteBatch(128, DistanceFieldFont.createDistanceFieldShader()),
            new DistanceFieldFont(Gdx.files.internal("fonts/digits.fnt"), true)
        );
    }

    @Override
    public void resize(final int width, final int height) {
        this.controls.run();
        this.match.finish();
        this.canvas.resize(width, height);
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.13f, 0.18f, 0.17f, 1f);
        this.match.update(Gdx.graphics.getDeltaTime());
        this.match.frame(this.canvas);
        this.ready.run();
        this.ready = () -> { };
    }

    @Override
    public void pause() {
        this.controls.run();
        this.match.finish();
    }

    @Override
    public void resume() {
        this.controls.run();
        this.match.finish();
    }

    @Override
    public void dispose() {
        this.canvas.dispose();
    }

    @Override
    public void run() {
        this.controls.run();
        this.match.run();
    }
}
