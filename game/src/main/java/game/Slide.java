/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Shared move rules for the model and animation, for example new Slide(tiles, direction).
 * Routes describe every original tile, including both halves of a merge.
 *
 * @since 0.1
 */
final class Slide implements Supplier<List<Motion>> {

    /**
     * Original board.
     */
    private final List<Integer> tiles;

    /**
     * Traversal from the movement edge.
     */
    private final Direction direction;

    /**
     * Encapsulates an immutable move request.
     *
     * @param tiles Original cells
     * @param direction Movement direction
     */
    Slide(final List<Integer> tiles, final Direction direction) {
        this.tiles = new ArrayList<>(tiles);
        this.direction = direction;
    }

    @Override
    public List<Motion> get() {
        final List<Motion> routes = new ArrayList<>(16);
        for (int line = 0; line < 4; ++line) {
            final List<Integer> compact = new ArrayList<>(4);
            for (int cell = 0; cell < 4; ++cell) {
                final int source = this.direction.index(line, cell);
                if (this.tiles.get(source) != 0) {
                    compact.add(source);
                }
            }
            int target = 0;
            int cell = 0;
            while (cell < compact.size()) {
                final int source = compact.get(cell);
                final int value = this.tiles.get(source);
                final int destination = this.direction.index(line, target);
                routes.add(new Motion(value, source, destination));
                if (cell + 1 < compact.size() && value == this.tiles.get(compact.get(cell + 1))) {
                    ++cell;
                    routes.add(new Motion(value, compact.get(cell), destination));
                }
                ++target;
                ++cell;
            }
        }
        return routes;
    }

    /**
     * Computes the settled board and merge points before a new tile appears.
     *
     * @param result Result destination
     * @param <T> Result type
     * @return Destination result
     */
    <T> T apply(final BiFunction<List<Integer>, Long, T> result) {
        final List<Integer> cells = new ArrayList<>(Collections.nCopies(16, 0));
        long score = 0L;
        for (final Motion motion : this.get()) {
            final int previous = cells.get(motion.target());
            final int value = Math.addExact(previous, motion.value());
            cells.set(motion.target(), value);
            if (previous != 0) {
                score = Math.addExact(score, value);
            }
        }
        return result.apply(cells, score);
    }
}
