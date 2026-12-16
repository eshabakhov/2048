/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import java.util.stream.Stream;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Checks scalable digit assets without a graphics context, for example mvnw test.
 *
 * @since 0.1
 */
final class DigitsTest {

    /**
     * Supplies every digit needed for arbitrary tile values.
     */
    @Test
    @DisplayName("The tile font contains every decimal digit")
    void covers() {
        MatcherAssert.assertThat(
            "The tile font is missing decimal digits",
            Stream.of('0', '1', '2', '3', '4', '5', '6', '7', '8', '9').allMatch(
                new BitmapFont.BitmapFontData(
                    new FileHandle("src/main/resources/fonts/digits.fnt"), true
                )::hasGlyph
            ),
            Matchers.is(true)
        );
    }

    /**
     * Leaves transparent distance-field borders outside the glyph measurements.
     */
    @Test
    @DisplayName("The tile font separates distance padding from visible letter height")
    void measures() {
        MatcherAssert.assertThat(
            "Distance padding distorted the visible glyph height",
            new BitmapFont.BitmapFontData(
                new FileHandle("src/main/resources/fonts/digits.fnt"), true
            ).capHeight, Matchers.allOf(Matchers.greaterThan(40f), Matchers.lessThan(55f))
        );
    }
}
