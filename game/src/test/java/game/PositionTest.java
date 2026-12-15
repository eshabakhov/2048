/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Verifies drawing behavior with local canvases, for example mvnw test.
 *
 * @since 0.1
 */
final class PositionTest {

    /**
     * Draws at an interior pointer location.
     */
    @Test
    @DisplayName("The point draws at the requested interior location")
    void follows() {
        final int column = ThreadLocalRandom.current().nextInt(19, 183);
        final List<Integer> canvas = new ArrayList<>(2);
        new Position(column, 101).confine(200, 190, 13).draw(
            (col, row) -> canvas.addAll(List.of(col, row))
        );
        MatcherAssert.assertThat(
            "The point missed the pointer location", canvas, Matchers.equalTo(List.of(column, 101))
        );
    }

    /**
     * Keeps the marker within the left and bottom edges.
     */
    @Test
    @DisplayName("The point keeps the marker inside the left and bottom edges")
    void confines() {
        final int margin = ThreadLocalRandom.current().nextInt(5, 23);
        final List<Integer> canvas = new ArrayList<>(2);
        new Position(-11, 209).confine(233, 179, margin).draw(
            (col, row) -> canvas.addAll(List.of(col, row))
        );
        MatcherAssert.assertThat(
            "The marker escaped the board", canvas, Matchers.equalTo(List.of(margin, 179 - margin))
        );
    }

    /**
     * Keeps the marker within the right and top edges.
     */
    @Test
    @DisplayName("The point keeps the marker inside the right and top edges")
    void limits() {
        final int margin = ThreadLocalRandom.current().nextInt(5, 23);
        final List<Integer> canvas = new ArrayList<>(2);
        new Position(300, -13).confine(233, 179, margin).draw(
            (col, row) -> canvas.addAll(List.of(col, row))
        );
        MatcherAssert.assertThat(
            "The marker crossed the edge", canvas, Matchers.equalTo(List.of(233 - margin, margin))
        );
    }

    /**
     * Preserves the original location when producing another point.
     */
    @Test
    @DisplayName("Confining a point preserves its original drawing location")
    void preserves() {
        final int column = ThreadLocalRandom.current().nextInt(-97, -13);
        final Point point = new Position(column, 51);
        final List<Integer> canvas = new ArrayList<>(2);
        point.confine(233, 179, 17);
        point.draw((col, row) -> canvas.addAll(List.of(col, row)));
        MatcherAssert.assertThat(
            "Confinement mutated the original point", canvas, Matchers.equalTo(List.of(column, 51))
        );
    }

    /**
     * Draws the same immutable point on independent concurrent canvases.
     *
     * @throws Exception If drawing fails or exceeds the deadline
     */
    @Test
    @DisplayName("The point draws consistently from concurrent threads")
    void shares() throws Exception {
        final int column = ThreadLocalRandom.current().nextInt(19, 183);
        final Point point = new Position(column, 101);
        final List<Integer> left = new ArrayList<>(2);
        final List<Integer> right = new ArrayList<>(2);
        CompletableFuture.allOf(
            CompletableFuture.runAsync(
                () -> point.draw((col, row) -> left.addAll(List.of(col, row)))
            ),
            CompletableFuture.runAsync(
                () -> point.draw((col, row) -> right.addAll(List.of(col, row)))
            )
        ).get(2, TimeUnit.SECONDS);
        MatcherAssert.assertThat(
            "Concurrent drawing lost a coordinate",
            List.of(left, right),
            Matchers.everyItem(Matchers.equalTo(List.of(column, 101)))
        );
    }
}
