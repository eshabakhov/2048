/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Checks external pause handling, for example mvnw test.
 *
 * @since 0.1
 */
final class GuardTest {

    /**
     * Keeps the board and score unchanged while paused.
     */
    @Test
    @DisplayName("Paused gameplay ignores moves and restart requests")
    void pauses() {
        final List<String> actual = new ArrayList<>(1);
        final Match match = new Guard(
            new Session(
                new Grid(List.of(0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 17L, bound -> 0),
                17L, (score, best) -> { }
            ),
            () -> false
        );
        match.accept(Direction.LEFT);
        match.run();
        match.resume();
        match.display((tiles, score) -> actual.add(String.format("%d %s", score, tiles)));
        MatcherAssert.assertThat(
            "Pause allowed the game to change",
            actual, Matchers.contains("17 [0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * Allows a subsequent move after the external pause is released.
     */
    @Test
    @DisplayName("Resuming external gameplay permits moves again")
    void resumes() {
        final AtomicBoolean enabled = new AtomicBoolean(false);
        final List<Integer> actual = new ArrayList<>(16);
        final Match match = new Guard(
            new Session(
                new Grid(List.of(0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0),
                0L, (score, best) -> { }
            ),
            enabled::get
        );
        match.accept(Direction.LEFT);
        enabled.set(true);
        match.accept(Direction.LEFT);
        match.display((tiles, score) -> actual.addAll(tiles));
        MatcherAssert.assertThat(
            "The resumed game ignored its move",
            actual, Matchers.contains(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        );
    }
}
