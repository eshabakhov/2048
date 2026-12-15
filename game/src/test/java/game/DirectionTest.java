/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.List;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Checks directional traversal, for example mvnw test.
 *
 * @since 0.1
 */
final class DirectionTest {

    /**
     * Traverses from the left edge.
     */
    @Test
    @DisplayName("The left direction visits each board cell from its movement edge")
    void left() {
        final List<Integer> actual = new ArrayList<>(16);
        for (int line = 0; line < 4; ++line) {
            for (int cell = 0; cell < 4; ++cell) {
                actual.add(Direction.LEFT.index(line, cell));
            }
        }
        MatcherAssert.assertThat(
            "The traversal visited incorrect board cells",
            actual,
            Matchers.contains(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15)
        );
    }

    /**
     * Traverses from the right edge.
     */
    @Test
    @DisplayName("The right direction visits each board cell from its movement edge")
    void right() {
        final List<Integer> actual = new ArrayList<>(16);
        for (int line = 0; line < 4; ++line) {
            for (int cell = 0; cell < 4; ++cell) {
                actual.add(Direction.RIGHT.index(line, cell));
            }
        }
        MatcherAssert.assertThat(
            "The traversal visited incorrect board cells",
            actual,
            Matchers.contains(3, 2, 1, 0, 7, 6, 5, 4, 11, 10, 9, 8, 15, 14, 13, 12)
        );
    }

    /**
     * Traverses from the up edge.
     */
    @Test
    @DisplayName("The up direction visits each board cell from its movement edge")
    void up() {
        final List<Integer> actual = new ArrayList<>(16);
        for (int line = 0; line < 4; ++line) {
            for (int cell = 0; cell < 4; ++cell) {
                actual.add(Direction.UP.index(line, cell));
            }
        }
        MatcherAssert.assertThat(
            "The traversal visited incorrect board cells",
            actual,
            Matchers.contains(0, 4, 8, 12, 1, 5, 9, 13, 2, 6, 10, 14, 3, 7, 11, 15)
        );
    }

    /**
     * Traverses from the down edge.
     */
    @Test
    @DisplayName("The down direction visits each board cell from its movement edge")
    void down() {
        final List<Integer> actual = new ArrayList<>(16);
        for (int line = 0; line < 4; ++line) {
            for (int cell = 0; cell < 4; ++cell) {
                actual.add(Direction.DOWN.index(line, cell));
            }
        }
        MatcherAssert.assertThat(
            "The traversal visited incorrect board cells",
            actual,
            Matchers.contains(12, 8, 4, 0, 13, 9, 5, 1, 14, 10, 6, 2, 15, 11, 7, 3)
        );
    }
}
