/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * A game canvas, for example play.display(canvas).
 *
 * @since 0.1
 */
interface Canvas extends BiConsumer<List<Integer>, Long>, Disposable {

    /**
     * Fits the projection to the drawing area.
     *
     * @param width Drawing width
     * @param height Drawing height
     */
    void resize(int width, int height);
}
