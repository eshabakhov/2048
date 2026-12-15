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
        this(messages, State.ACTIVE, false, 0L);
    }

    /**
     * Restores a previously announced phase.
     *
     * @param messages Transition destination
     * @param phase Saved phase
     * @param reached Saved victory flag
     * @param score Saved score
     */
    Progress(
        final BiConsumer<State, Long> messages, final State phase,
        final boolean reached, final long score
    ) {
        this.messages = messages;
        this.phase = phase;
        this.acknowledged = reached;
        this.score = score;
    }

    @Override
    public State phase() {
        return this.phase;
    }

    @Override
    public boolean reached() {
        return this.acknowledged;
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
