/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * A playable session, for example match.accept(Direction.LEFT) or match.run() to restart.
 *
 * @since 0.1
 */
interface Match extends Consumer<Direction>, Runnable {

    /**
     * Presents the current board without changing the session.
     *
     * @param screen Board destination
     */
    void display(BiConsumer<List<Integer>, Long> screen);

    /**
     * Continues after acknowledging victory without changing the board.
     */
    void resume();
}
