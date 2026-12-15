/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.function.UnaryOperator;

/**
 * Fits a measured label into a tile, for example new Scale(112, 4).apply(80f).
 *
 * @since 0.1
 */
final class Scale implements UnaryOperator<Float> {

    /**
     * Available text width.
     */
    private final float width;

    /**
     * Largest permitted font scale.
     */
    private final float maximum;

    /**
     * Encapsulates label bounds.
     *
     * @param width Available text width
     * @param maximum Largest scale
     */
    Scale(final float width, final float maximum) {
        this.width = width;
        this.maximum = maximum;
    }

    @Override
    public Float apply(final Float measurement) {
        return Math.min(this.maximum, this.width / measurement);
    }
}
