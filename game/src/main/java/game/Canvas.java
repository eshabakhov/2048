/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import java.util.function.Consumer;

/**
 * A game canvas, for example animation.frame(canvas).
 *
 * @since 0.1
 */
interface Canvas extends Consumer<List<Tile>>, Disposable {

    /**
     * Fits the projection to the drawing area.
     *
     * @param width Drawing width
     * @param height Drawing height
     */
    void resize(int width, int height);
}
