/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.List;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Exercises board outcomes, for example mvnw test.
 *
 * @since 0.1
 */
final class OutcomeTest {

    /**
     * A full board without adjacent equals ends the game.
     */
    @Test
    @DisplayName("A full board without adjacent equals ends the game")
    void loses() {
        MatcherAssert.assertThat(
            "The board selected an incorrect outcome",
            new Outcome(List.of(2, 4, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2)).apply(false),
            Matchers.equalTo(State.LOST)
        );
    }

    /**
     * A full board with a horizontal merge remains playable.
     */
    @Test
    @DisplayName("A full board with a horizontal merge remains playable")
    void horizontal() {
        MatcherAssert.assertThat(
            "The board selected an incorrect outcome",
            new Outcome(List.of(2, 2, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2)).apply(false),
            Matchers.equalTo(State.ACTIVE)
        );
    }

    /**
     * A full board with a vertical merge remains playable.
     */
    @Test
    @DisplayName("A full board with a vertical merge remains playable")
    void vertical() {
        MatcherAssert.assertThat(
            "The board selected an incorrect outcome",
            new Outcome(List.of(2, 4, 2, 4, 2, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2)).apply(false),
            Matchers.equalTo(State.ACTIVE)
        );
    }

    /**
     * A board with a free cell remains playable.
     */
    @Test
    @DisplayName("A board with a free cell remains playable")
    void empty() {
        MatcherAssert.assertThat(
            "The board selected an incorrect outcome",
            new Outcome(List.of(2, 4, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 0)).apply(false),
            Matchers.equalTo(State.ACTIVE)
        );
    }

    /**
     * The first 2048 tile takes precedence over game over.
     */
    @Test
    @DisplayName("The first 2048 tile takes precedence over game over")
    void wins() {
        MatcherAssert.assertThat(
            "The board selected an incorrect outcome",
            new Outcome(List.of(2048, 4, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2)).apply(false),
            Matchers.equalTo(State.WON)
        );
    }

    /**
     * An acknowledged victory allows game over to be detected.
     */
    @Test
    @DisplayName("An acknowledged victory allows game over to be detected")
    void acknowledges() {
        MatcherAssert.assertThat(
            "The board selected an incorrect outcome",
            new Outcome(List.of(2048, 4, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2)).apply(true),
            Matchers.equalTo(State.LOST)
        );
    }

    /**
     * A continued game with 2048 remains playable.
     */
    @Test
    @DisplayName("A continued game with 2048 remains playable")
    void continues() {
        MatcherAssert.assertThat(
            "The board selected an incorrect outcome",
            new Outcome(List.of(2048, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)).apply(true),
            Matchers.equalTo(State.ACTIVE)
        );
    }

    /**
     * Equal cells across a row boundary cannot merge.
     */
    @Test
    @DisplayName("Equal cells across a row boundary cannot merge")
    void edges() {
        MatcherAssert.assertThat(
            "The board selected an incorrect outcome",
            new Outcome(List.of(2, 4, 2, 16, 16, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2)).apply(false),
            Matchers.equalTo(State.LOST)
        );
    }
}
