/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * An immutable game state, for example play.move(Direction.LEFT).display(screen).
 *
 * @since 0.1
 */
interface Play {

    /**
     * Starts a fresh game with two randomly placed tiles and zero score.
     *
     * @return Initial game
     */
    Play begin();

    /**
     * Produces a completed move including its new tile.
     *
     * @param direction Movement direction
     * @return Resulting game
     */
    Play move(Direction direction);

    /**
     * Presents the board in row-major order and its accumulated score.
     *
     * @param screen State destination
     */
    void display(BiConsumer<List<Integer>, Long> screen);
}
