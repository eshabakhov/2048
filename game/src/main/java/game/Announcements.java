/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Defers outcome panels until the move is visible, for example announcements.run().
 * Only the latest phase matters when restarting or continuing a terminal game.
 *
 * @since 0.1
 */
final class Announcements implements BiConsumer<State, Long>, Runnable {

    /**
     * Visible message destination.
     */
    private final BiConsumer<State, Long> destination;

    /**
     * Pending message, if any.
     */
    private final List<Runnable> pending;

    /**
     * Encapsulates the message destination.
     *
     * @param destination Visible message destination
     */
    Announcements(final BiConsumer<State, Long> destination) {
        this.destination = destination;
        this.pending = new ArrayList<>(1);
    }

    @Override
    public void accept(final State state, final Long score) {
        this.pending.clear();
        this.pending.add(() -> this.destination.accept(state, score));
    }

    @Override
    public void run() {
        final List<Runnable> messages = new ArrayList<>(this.pending);
        this.pending.clear();
        messages.forEach(Runnable::run);
    }
}
