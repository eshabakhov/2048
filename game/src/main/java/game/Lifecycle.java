/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Victory and loss transitions, for example lifecycle.resume() after winning.
 *
 * @since 0.1
 */
interface Lifecycle extends BiConsumer<List<Integer>, Long>, Runnable {

    /**
     * Continues a game after acknowledging victory.
     */
    void resume();

    /**
     * Decides whether the current state accepts moves.
     *
     * @return Whether gameplay may proceed
     */
    boolean permits();

    /**
     * Current message state.
     *
     * @return Session phase
     */
    State phase();

    /**
     * Whether victory has been reached in this game.
     *
     * @return Victory flag
     */
    boolean reached();
}
