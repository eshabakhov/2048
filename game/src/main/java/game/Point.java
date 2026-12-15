/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.function.BiConsumer;

/**
 * A board point that places a drawing operation, for example point.draw(canvas).
 *
 * @since 0.1
 */
interface Point {

    /**
     * Confines this point to the drawable board area.
     *
     * @param width Board width
     * @param height Board height
     * @param margin Required inset
     * @return Confined point
     */
    Point confine(int width, int height, int margin);

    /**
     * Places an operation at this point.
     *
     * @param canvas Drawing operation
     */
    void draw(BiConsumer<Integer, Integer> canvas);
}
