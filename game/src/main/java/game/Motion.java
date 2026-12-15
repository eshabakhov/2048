/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

/**
 * One tile's route through a move, for example new Motion(2, 3, 0).
 * Two merging tiles have the same destination and retain their original values.
 *
 * @since 0.1
 */
final class Motion {

    /**
     * Original value.
     */
    private final int value;

    /**
     * Original row-major cell.
     */
    private final int source;

    /**
     * Destination row-major cell.
     */
    private final int target;

    /**
     * Encapsulates a route.
     *
     * @param value Original value
     * @param source Original cell
     * @param target Destination cell
     */
    Motion(final int value, final int source, final int target) {
        this.value = value;
        this.source = source;
        this.target = target;
    }

    /**
     * Identifies the destination for merging.
     *
     * @return Destination cell
     */
    int target() {
        return this.target;
    }

    /**
     * Supplies the original value for merging.
     *
     * @return Original value
     */
    int value() {
        return this.value;
    }

    /**
     * Interpolates in board coordinates.
     *
     * @param fraction Movement fraction from zero to one
     * @return Visible tile
     */
    Tile at(final double fraction) {
        return new Tile(
            this.value,
            (float) (this.source % 4 + (this.target % 4 - this.source % 4) * fraction),
            (float) (
                Math.floorDiv(this.source, 4)
                    + (Math.floorDiv(this.target, 4) - Math.floorDiv(this.source, 4)) * fraction
            ),
            1f
        );
    }
}
