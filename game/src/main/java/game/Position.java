/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.function.BiConsumer;

/**
 * Immutable board position, for example new Position(25, 50).draw(canvas).
 *
 * @since 0.1
 */
final class Position implements Point {

    /**
     * Horizontal coordinate.
     */
    private final int column;

    /**
     * Vertical coordinate.
     */
    private final int row;

    /**
     * Encapsulates a location measured from the upper left corner.
     *
     * @param column Horizontal coordinate
     * @param row Vertical coordinate
     */
    Position(final int column, final int row) {
        this.column = column;
        this.row = row;
    }

    // @checkstyle NoJavadocForOverriddenMethods disable
    /**
     * Confines the point while preserving this position.
     *
     * @param width Board width
     * @param height Board height
     * @param margin Required inset
     * @return Confined point
     */
    @Override
    public Point confine(final int width, final int height, final int margin) {
        return new Position(
            Math.max(margin, Math.min(width - margin, this.column)),
            Math.max(margin, Math.min(height - margin, this.row))
        );
    }

    /**
     * Places a drawing operation without exposing coordinate accessors.
     *
     * @param canvas Drawing operation
     */
    @Override
    public void draw(final BiConsumer<Integer, Integer> canvas) {
        canvas.accept(this.column, this.row);
    }
}
// @checkstyle NoJavadocForOverriddenMethods enable
