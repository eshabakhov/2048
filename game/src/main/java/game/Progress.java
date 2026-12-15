/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Tracks a game's victory and loss transitions, for example new Progress(messages).
 *
 * @since 0.1
 */
final class Progress implements Lifecycle {

    /**
     * Current session phase.
     */
    private State phase;

    /**
     * Whether this game has already announced victory.
     */
    private boolean acknowledged;

    /**
     * Score associated with the current message.
     */
    private long score;

    /**
     * Transition destination.
     */
    private final BiConsumer<State, Long> messages;

    /**
     * Encapsulates the transition destination.
     *
     * @param messages Transition destination
     */
    Progress(final BiConsumer<State, Long> messages) {
        this.messages = messages;
        this.phase = State.ACTIVE;
        this.acknowledged = false;
        this.score = 0L;
    }

    @Override
    public void accept(final List<Integer> tiles, final Long points) {
        if (this.permits()) {
            this.score = points;
            final State next = new Outcome(tiles).apply(this.acknowledged);
            if (next != this.phase) {
                this.phase = next;
                this.acknowledged = this.acknowledged || next == State.WON;
                this.messages.accept(next, points);
            }
        }
    }

    @Override
    public void run() {
        this.phase = State.ACTIVE;
        this.acknowledged = false;
        this.score = 0L;
        this.messages.accept(this.phase, this.score);
    }

    @Override
    public void resume() {
        if (this.phase == State.WON) {
            this.phase = State.ACTIVE;
            this.messages.accept(this.phase, this.score);
        }
    }

    @Override
    public boolean permits() {
        return this.phase.getAsBoolean();
    }
}
