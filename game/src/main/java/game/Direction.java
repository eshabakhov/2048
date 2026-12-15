/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

/**
 * Movement edges, for example Direction.LEFT.index(1, 2).
 *
 * @since 0.1
 */
enum Direction implements Layout {

    /**
     * Left edge.
     */
    LEFT(0, 4, 1),

    /**
     * Right edge.
     */
    RIGHT(3, 4, -1),

    /**
     * Top edge.
     */
    UP(0, 1, 4),

    /**
     * Bottom edge.
     */
    DOWN(12, 1, -4);

    /**
     * Edge origin.
     */
    private final int origin;

    /**
     * Distance between lines.
     */
    private final int stride;

    /**
     * Distance between cells.
     */
    private final int step;

    /**
     * Encapsulates traversal, for example the left edge uses (0, 4, 1).
     *
     * @param origin Edge origin
     * @param stride Line stride
     * @param step Cell step
     */
    Direction(final int origin, final int stride, final int step) {
        this.origin = origin;
        this.stride = stride;
        this.step = step;
    }

    @Override
    public int index(final int line, final int cell) {
        return this.origin + line * this.stride + cell * this.step;
    }
}
