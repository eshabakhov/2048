/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Checks the rules through observable board states, for example mvnw test.
 *
 * @since 0.1
 */
final class GridTest {

    /**
     * A new game places two tiles in different cells.
     */
    @Test
    @DisplayName("A new game places two tiles in different cells")
    void begins() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            List.of(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            0L,
            bound -> 0
        ).begin().display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("0 [2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * A move merges pairs left.
     */
    @Test
    @DisplayName("A move merges pairs left")
    void left() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            List.of(2, 2, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            0L,
            bound -> bound - 1
        ).move(Direction.LEFT).display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("8 [4, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4]")
        );
    }

    /**
     * A move merges pairs right.
     */
    @Test
    @DisplayName("A move merges pairs right")
    void right() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            List.of(2, 2, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            0L,
            bound -> 0
        ).move(Direction.RIGHT).display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("8 [2, 0, 4, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * A move merges pairs up.
     */
    @Test
    @DisplayName("A move merges pairs up")
    void up() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            List.of(2, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0),
            0L,
            bound -> 0
        ).move(Direction.UP).display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("8 [4, 2, 0, 0, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * A move merges pairs down.
     */
    @Test
    @DisplayName("A move merges pairs down")
    void down() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            List.of(2, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0),
            0L,
            bound -> 0
        ).move(Direction.DOWN).display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("8 [2, 0, 0, 0, 0, 0, 0, 0, 4, 0, 0, 0, 4, 0, 0, 0]")
        );
    }

    /**
     * A merged tile cannot merge again during the same move.
     */
    @Test
    @DisplayName("A merged tile cannot merge again during the same move")
    void chains() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            List.of(2, 2, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            17L,
            bound -> 0
        ).move(Direction.LEFT).display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("21 [4, 4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * A move slides tiles across empty cells.
     */
    @Test
    @DisplayName("A move slides tiles across empty cells")
    void slides() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            List.of(0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            7L,
            bound -> 0
        ).move(Direction.LEFT).display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("7 [2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * An unchanged move preserves the score and tiles.
     */
    @Test
    @DisplayName("An unchanged move preserves the score and tiles")
    void preserves() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            List.of(2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            23L,
            bound -> {
                throw new AssertionError("Unexpected random draw");
            }
        ).move(Direction.LEFT).display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("23 [2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * A full board without equal neighbours preserves its state.
     */
    @Test
    @DisplayName("A full board without equal neighbours preserves its state")
    void full() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            List.of(2, 4, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2),
            31L,
            bound -> {
                throw new AssertionError("Unexpected random draw");
            }
        ).move(Direction.UP).display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("31 [2, 4, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2]")
        );
    }

    /**
     * A move preserves the original immutable board.
     */
    @Test
    @DisplayName("A move preserves the original immutable board")
    void retains() {
        final Play original = new Grid(
            List.of(0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            11L,
            bound -> 0
        );
        original.move(Direction.LEFT);
        final List<String> actual = new ArrayList<>(1);
        original.display(
            (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
        );
        MatcherAssert.assertThat(
            "The board produced an incorrect state",
            actual,
            Matchers.contains("11 [0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * Covers every equally likely random value choice.
     */
    @Test
    @DisplayName("Nine random choices produce two and the tenth produces four")
    void distributes() {
        final List<Integer> actual = new ArrayList<>(10);
        for (int roll = 0; roll < 10; ++roll) {
            final int choice = roll;
            new Grid(
                List.of(0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                0L,
                bound -> choice
            ).move(Direction.LEFT).display(
                (tiles, score) -> actual.add(Collections.frequency(tiles, 4))
            );
        }
        MatcherAssert.assertThat(
            "Tile generation violated the ninety percent distribution",
            actual, Matchers.contains(0, 0, 0, 0, 0, 0, 0, 0, 0, 1)
        );
    }

    /**
     * Detaches the model from changes to the caller's initial collection.
     */
    @Test
    @DisplayName("Changing the original collection preserves the game snapshot")
    void detaches() {
        final List<Integer> cells = new ArrayList<>(Collections.nCopies(16, 0));
        final Play play = new Grid(cells, 0L, bound -> 0);
        cells.set(ThreadLocalRandom.current().nextInt(16), 2048);
        final List<Integer> actual = new ArrayList<>(1);
        play.display((tiles, score) -> actual.add(Collections.frequency(tiles, 0)));
        MatcherAssert.assertThat(
            "The original collection changed the game", actual, Matchers.contains(16)
        );
    }

    /**
     * Starts a fresh game after an existing scored position.
     */
    @Test
    @DisplayName("Starting a game replaces the previous board and clears its score")
    void restarts() {
        final List<String> actual = new ArrayList<>(1);
        new Grid(
            Collections.nCopies(16, 2048),
            ThreadLocalRandom.current().nextLong(1, 1000),
            bound -> 0
        ).begin().display((tiles, score) -> actual.add(String.format("%d %s", score, tiles)));
        MatcherAssert.assertThat(
            "Starting a game retained the previous position or score",
            actual, Matchers.contains("0 [2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * Accumulates merges across several rows.
     */
    @Test
    @DisplayName("A move adds every merged tile value to the existing score")
    void accumulates() {
        final List<Long> actual = new ArrayList<>(1);
        new Grid(
            List.of(2, 2, 0, 0, 4, 4, 0, 0, 8, 8, 0, 0, 16, 16, 0, 0),
            73L,
            bound -> 0
        ).move(Direction.LEFT).display((tiles, score) -> actual.add(score));
        MatcherAssert.assertThat(
            "The move lost points from merged rows", actual, Matchers.contains(133L)
        );
    }

    /**
     * Allows concurrent moves from one immutable snapshot.
     *
     * @throws Exception If a move fails or exceeds the deadline
     */
    @Test
    @DisplayName("Concurrent moves from one snapshot produce independent complete games")
    void shares() throws Exception {
        final Play play = new Grid(
            List.of(2, 2, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            0L,
            bound -> 0
        );
        final Queue<String> actual = new ConcurrentLinkedQueue<>();
        CompletableFuture.allOf(
            CompletableFuture.runAsync(
                () -> play.move(Direction.LEFT).display(
                    (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
                )
            ),
            CompletableFuture.runAsync(
                () -> play.move(Direction.LEFT).display(
                    (tiles, score) -> actual.add(String.format("%d %s", score, tiles))
                )
            )
        ).get(2, TimeUnit.SECONDS);
        MatcherAssert.assertThat(
            "Concurrent moves corrupted the game state",
            actual,
            Matchers.contains(
                "8 [4, 4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]",
                "8 [4, 4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]"
            )
        );
    }
}
