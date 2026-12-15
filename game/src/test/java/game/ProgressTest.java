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
 * Exercises victory acknowledgement, for example mvnw test.
 *
 * @since 0.1
 */
final class ProgressTest {

    /**
     * Notifies victory once while waiting for the player.
     */
    @Test
    @DisplayName("Victory is reported once until the player continues")
    void waits() {
        final List<State> actual = new ArrayList<>(1);
        final Lifecycle progress = new Progress((state, score) -> actual.add(state));
        progress.accept(List.of(2048, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 2048L);
        progress.accept(List.of(2048, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 2048L);
        MatcherAssert.assertThat(
            "Victory was reported repeatedly", actual, Matchers.contains(State.WON)
        );
    }

    /**
     * Suppresses further victories after continuing.
     */
    @Test
    @DisplayName("Continuing suppresses further victory messages in the same game")
    void continues() {
        final List<State> actual = new ArrayList<>(2);
        final Lifecycle progress = new Progress((state, score) -> actual.add(state));
        progress.accept(List.of(2048, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 2048L);
        progress.resume();
        progress.accept(List.of(4096, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 6144L);
        MatcherAssert.assertThat(
            "Continuing repeated the victory", actual, Matchers.contains(State.WON, State.ACTIVE)
        );
    }

    /**
     * Allows a subsequent game to report its own victory.
     */
    @Test
    @DisplayName("A new game can report victory again")
    void resets() {
        final List<State> actual = new ArrayList<>(3);
        final Lifecycle progress = new Progress((state, score) -> actual.add(state));
        progress.accept(List.of(2048, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 2048L);
        progress.run();
        progress.accept(List.of(2048, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 2048L);
        MatcherAssert.assertThat(
            "A new game suppressed its victory",
            actual, Matchers.contains(State.WON, State.ACTIVE, State.WON)
        );
    }

    /**
     * Prevents moving while the victory message is visible.
     */
    @Test
    @DisplayName("A victory message blocks game moves")
    void blocks() {
        final Lifecycle progress = new Progress((state, score) -> { });
        progress.accept(List.of(2048, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 2048L);
        MatcherAssert.assertThat(
            "The victory message allowed a move", progress.permits(), Matchers.is(false)
        );
    }
}
