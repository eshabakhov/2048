/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntUnaryOperator;

/**
 * Immutable 2048 board with injected random choices.
 * Use new Grid(cells, score, random).begin() to start a fresh game.
 * The random operation must choose an integer from zero inclusive to its bound exclusive.
 * Cells contain sixteen row-major values, with zero denoting an empty cell.
 *
 * @since 0.1
 */
final class Grid implements Play {

    /**
     * Row-major tile values.
     */
    private final List<Integer> tiles;

    /**
     * Accumulated merge score.
     */
    private final long score;

    /**
     * Bounded random choices.
     */
    private final IntUnaryOperator random;

    /**
     * Encapsulates a snapshot and its random source.
     *
     * @param tiles Sixteen row-major cell values
     * @param score Accumulated score
     * @param random Bounded random operation
     */
    Grid(final List<Integer> tiles, final long score, final IntUnaryOperator random) {
        this.tiles = new ArrayList<>(tiles);
        this.score = score;
        this.random = random;
    }

    @Override
    public Play begin() {
        return new Grid(Collections.nCopies(16, 0), 0L, this.random).spawn().spawn();
    }

    @Override
    public Play move(final Direction direction) {
        final List<Integer> result = new ArrayList<>(Collections.nCopies(16, 0));
        long points = this.score;
        for (int line = 0; line < 4; ++line) {
            final List<Integer> compact = new ArrayList<>(4);
            for (int cell = 0; cell < 4; ++cell) {
                final int value = this.tiles.get(direction.index(line, cell));
                if (value != 0) {
                    compact.add(value);
                }
            }
            int target = 0;
            int cell = 0;
            while (cell < compact.size()) {
                int value = compact.get(cell);
                if (cell + 1 < compact.size() && value == compact.get(cell + 1)) {
                    value = Math.multiplyExact(value, 2);
                    points = Math.addExact(points, value);
                    ++cell;
                }
                result.set(direction.index(line, target), value);
                ++target;
                ++cell;
            }
        }
        Play next = this;
        if (!result.equals(this.tiles)) {
            next = new Grid(result, points, this.random).spawn();
        }
        return next;
    }

    @Override
    public void display(final BiConsumer<List<Integer>, Long> screen) {
        screen.accept(Collections.unmodifiableList(this.tiles), this.score);
    }

    // @checkstyle NoJavadocForPrivateMethods (7 lines)
    /**
     * Places one tile in a uniformly selected empty cell.
     * Nine of ten value choices produce two and the remaining choice produces four.
     *
     * @return Board with one additional tile
     */
    private Grid spawn() {
        final List<Integer> empty = new ArrayList<>(16);
        for (int cell = 0; cell < this.tiles.size(); ++cell) {
            if (this.tiles.get(cell) == 0) {
                empty.add(cell);
            }
        }
        final int cell = empty.get(this.random.applyAsInt(empty.size()));
        final int choice = this.random.applyAsInt(10);
        final List<Integer> result = new ArrayList<>(this.tiles);
        int value = 2;
        if (choice == 9) {
            value = 4;
        }
        result.set(cell, value);
        return new Grid(result, this.score, this.random);
    }
}
