/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.graphics.Color;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Checks tile distinctions, for example mvnw test.
 *
 * @since 0.1
 */
final class PigmentTest {

    /**
     * Keeps the standard tile values visually distinct.
     */
    @Test
    @DisplayName("Standard tile values have distinct colors")
    void distinguishes() {
        final Set<Color> actual = new HashSet<>(12);
        for (final int value : List.of(0, 2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048)) {
            new Pigment(value).accept(actual::add);
        }
        MatcherAssert.assertThat(
            "Tile colors lost their distinctions", actual, Matchers.hasSize(12)
        );
    }

    /**
     * Keeps larger tiles distinguishable after reaching 2048.
     */
    @Test
    @DisplayName("Tiles above 2048 retain distinct colors")
    void continues() {
        final Set<Color> actual = new HashSet<>(3);
        for (final int value : List.of(4096, 8192, 16_384)) {
            new Pigment(value).accept(actual::add);
        }
        MatcherAssert.assertThat(
            "Large tiles lost their color distinctions", actual, Matchers.hasSize(3)
        );
    }
}
