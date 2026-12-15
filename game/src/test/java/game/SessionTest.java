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

    /**
     * Preserves the winning snapshot while awaiting acknowledgement.
     */
    @Test
    @DisplayName("Moves are ignored while the victory message is visible")
    void blocks() {
        final List<String> actual = new ArrayList<>(1);
        final Match match = new Session(
            new Grid(List.of(1024, 1024, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0),
            0L, (score, best) -> { }, new Progress((state, score) -> { })
        );
        match.accept(Direction.LEFT);
        match.accept(Direction.RIGHT);
        match.display((tiles, score) -> actual.add(String.format("%d %s", score, tiles)));
        MatcherAssert.assertThat(
            "The winning position accepted another move",
            actual, Matchers.contains("2048 [2048, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * Continues without generating a tile or changing the score.
     */
    @Test
    @DisplayName("Continuing after victory preserves the exact board and score")
    void continues() {
        final List<String> actual = new ArrayList<>(2);
        final Match match = new Session(
            new Grid(List.of(1024, 1024, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0),
            0L, (score, best) -> { }, new Progress((state, score) -> { })
        );
        match.accept(Direction.LEFT);
        match.display((tiles, score) -> actual.add(String.format("%d %s", score, tiles)));
        match.resume();
        match.display((tiles, score) -> actual.add(String.format("%d %s", score, tiles)));
        MatcherAssert.assertThat(
            "Continuing changed the winning position",
            actual, Matchers.contains(
                "2048 [2048, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]",
                "2048 [2048, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]"
            )
        );
    }

    /**
     * Reports loss after a final successful move fills the board.
     */
    @Test
    @DisplayName("The last successful move reports game over with its final score")
    void loses() {
        final List<String> actual = new ArrayList<>(1);
        final Match match = new Session(
            new Grid(
                List.of(2, 0, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2, 4, 8, 16, 32),
                73L, bound -> 0
            ),
            0L, (score, best) -> { },
            new Progress((state, score) -> actual.add(String.format("%s %d", state, score)))
        );
        match.accept(Direction.LEFT);
        match.accept(Direction.RIGHT);
        match.resume();
        MatcherAssert.assertThat(
            "The terminal position reported an incorrect result",
            actual, Matchers.contains("LOST 73")
        );
    }

    /**
     * Offers victory before reporting a terminal winning board.
     */
    @Test
    @DisplayName("Continuing a terminal winning board reports game over")
    void terminal() {
        final List<State> actual = new ArrayList<>(3);
        final Match match = new Session(
            new Grid(
                List.of(1024, 1024, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2, 4, 8, 16, 32),
                0L, bound -> 0
            ),
            0L, (score, best) -> { }, new Progress((state, score) -> actual.add(state))
        );
        match.accept(Direction.LEFT);
        match.resume();
        MatcherAssert.assertThat(
            "The terminal winning board remained playable",
            actual, Matchers.contains(State.WON, State.ACTIVE, State.LOST)
        );
    }

    /**
     * Starts a fresh game after losing.
     */
    @Test
    @DisplayName("Restarting after game over clears the board and preserves the best score")
    void recovers() {
        final List<Long> actual = new ArrayList<>(4);
        final Match match = new Session(
            new Grid(
                List.of(2, 0, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2, 4, 8, 16, 32),
                73L, bound -> 0
            ),
            0L, (score, best) -> actual.addAll(List.of(score, best)),
            new Progress((state, score) -> { })
        );
        match.accept(Direction.LEFT);
        match.run();
        MatcherAssert.assertThat(
            "Restarting after loss discarded the best score",
            actual, Matchers.contains(73L, 73L, 0L, 73L)
        );
    }
}
