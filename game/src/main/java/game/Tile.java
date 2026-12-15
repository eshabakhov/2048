/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

/**
 * A visible tile in logical board coordinates, for example new Tile(4, 1f, 0f, 1.1f).
 *
 * @since 0.1
 */
final class Tile {

    /**
     * Displayed value.
     */
    private final int value;

    /**
     * Horizontal cell coordinate.
     */
    private final float column;

    /**
     * Vertical cell coordinate.
     */
    private final float row;

    /**
     * Scale around the tile's center.
     */
    private final float scale;

    /**
     * Encapsulates a visible tile.
     *
     * @param value Displayed value
     * @param column Horizontal cell coordinate
     * @param row Vertical cell coordinate
     * @param scale Tile scale
     */
    Tile(final int value, final float column, final float row, final float scale) {
        this.value = value;
        this.column = column;
        this.row = row;
        this.scale = scale;
    }

    /**
     * Supplies the label and pigment value.
     *
     * @return Tile value
     */
    int value() {
        return this.value;
    }

    /**
     * Locates the left edge in the logical canvas.
     *
     * @return Horizontal coordinate
     */
    float left() {
        return 16f + this.column * 156f + 70f * (1f - this.scale);
    }

    /**
     * Locates the top edge in the logical canvas.
     *
     * @return Vertical coordinate
     */
    float top() {
        return 16f + this.row * 156f + 70f * (1f - this.scale);
    }

    /**
     * Measures the scaled tile edge.
     *
     * @return Edge length
     */
    float size() {
        return 140f * this.scale;
    }
}
