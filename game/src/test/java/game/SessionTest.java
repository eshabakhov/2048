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
 * Exercises score reporting and restart, for example mvnw test.
 *
 * @since 0.1
 */
final class SessionTest {

    /**
     * Reports the score produced by a completed move.
     */
    @Test
    @DisplayName("A completed move updates both the score and the best result")
    void scores() {
        final List<Long> actual = new ArrayList<>(2);
        new Session(
            new Grid(List.of(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0),
            0L, (score, best) -> actual.addAll(List.of(score, best))
        ).accept(Direction.LEFT);
        MatcherAssert.assertThat(
            "The session lost the completed move score", actual, Matchers.contains(4L, 4L)
        );
    }

    /**
     * Retains a higher best result after a move.
     */
    @Test
    @DisplayName("A smaller score preserves the previous best result")
    void retains() {
        final List<Long> actual = new ArrayList<>(2);
        new Session(
            new Grid(List.of(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0),
            97L, (score, best) -> actual.addAll(List.of(score, best))
        ).accept(Direction.LEFT);
        MatcherAssert.assertThat(
            "The session lowered the best result", actual, Matchers.contains(4L, 97L)
        );
    }

    /**
     * Preserves the best score while starting a fresh game.
     */
    @Test
    @DisplayName("Restart clears the current score and preserves the best result")
    void restarts() {
        final List<Long> actual = new ArrayList<>(4);
        final Match match = new Session(
            new Grid(List.of(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0),
            0L, (score, best) -> actual.addAll(List.of(score, best))
        );
        match.accept(Direction.LEFT);
        match.run();
        MatcherAssert.assertThat(
            "Restart discarded the best result", actual, Matchers.contains(4L, 4L, 0L, 4L)
        );
    }

    /**
     * Presents a fresh board after restart.
     */
    @Test
    @DisplayName("Restart replaces the board with exactly two initial tiles")
    void begins() {
        final List<Integer> actual = new ArrayList<>(16);
        final Match match = new Session(
            new Grid(List.of(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0),
            0L, (score, best) -> { }
        );
        match.accept(Direction.RIGHT);
        match.run();
        match.display((tiles, score) -> actual.addAll(tiles));
        MatcherAssert.assertThat(
            "Restart retained tiles from the previous game",
            actual, Matchers.contains(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        );
    }
}
