/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.concurrent.ThreadLocalRandom;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Verifies label bounds, for example mvnw test.
 *
 * @since 0.1
 */
final class ScaleTest {

    /**
     * Fits long labels inside the available tile width.
     */
    @Test
    @DisplayName("Long tile labels fit inside the available width")
    void fits() {
        final float width = ThreadLocalRandom.current().nextInt(200, 500);
        MatcherAssert.assertThat(
            "The label exceeded its tile width",
            Double.valueOf(new Scale(112, 4).apply(width) * width),
            Matchers.closeTo(112, 0.001)
        );
    }

    /**
     * Limits enlargement of short labels.
     */
    @Test
    @DisplayName("Short labels respect the maximum font scale")
    void limits() {
        MatcherAssert.assertThat(
            "The label exceeded the maximum font scale",
            new Scale(112, 4).apply(12f), Matchers.equalTo(4f)
        );
    }
}
