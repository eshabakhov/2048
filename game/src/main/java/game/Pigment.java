/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.graphics.Color;
import java.util.List;
import java.util.function.Consumer;

/**
 * Tile colors, for example new Pigment(2048).accept(shapes::setColor).
 *
 * @since 0.1
 */
final class Pigment implements Consumer<Consumer<Color>> {

    /**
     * Tile value.
     */
    private final int value;

    /**
     * Encapsulates the tile value to paint.
     *
     * @param value Tile value
     */
    Pigment(final int value) {
        this.value = value;
    }

    @Override
    public void accept(final Consumer<Color> canvas) {
        int index = 0;
        if (this.value > 0) {
            index = Integer.numberOfTrailingZeros(this.value);
        }
        final List<Integer> palette = List.of(
            0x394B45FF, 0xE8E4D8FF, 0xD2DEC7FF, 0xF2B179FF,
            0xF59563FF, 0xF67C5FFF, 0xF65E3BFF, 0xEDCF72FF,
            0xEDCC61FF, 0xEDC850FF, 0xEDC53FFF, 0xEDC22EFF
        );
        final Color color = new Color(palette.get(Math.min(index, palette.size() - 1)));
        if (index >= palette.size()) {
            color.fromHsv(index * 37 % 360, 0.55f, 0.5f);
        }
        canvas.accept(color);
    }
}
