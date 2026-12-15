/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * A session with a best result, for example new Session(play, 0L, scores).
 * Restart retains the best result for the lifetime of this session.
 *
 * @since 0.1
 */
final class Session implements Match {

    /**
     * Current immutable position.
     */
    private Play play;

    /**
     * Highest score in this session.
     */
    private long best;

    /**
     * Score destination.
     */
    private final BiConsumer<Long, Long> totals;

    /**
     * Victory and loss transitions.
     */
    private final Lifecycle progress;

    /**
     * Encapsulates a position, best result and score destination.
     *
     * @param play Initial position
     * @param best Previous best score
     * @param totals Score destination
     */
    Session(final Play play, final long best, final BiConsumer<Long, Long> totals) {
        this(play, best, totals, new Progress((state, score) -> { }));
    }

    /**
     * Encapsulates state transitions, for example new Session(play, 0L, totals, progress).
     *
     * @param play Initial position
     * @param best Previous best score
     * @param totals Score destination
     * @param progress Victory and loss transitions
     */
    Session(
        final Play play, final long best,
        final BiConsumer<Long, Long> totals, final Lifecycle progress
    ) {
        this.play = play;
        this.best = best;
        this.totals = totals;
        this.progress = progress;
    }

    @Override
    public void accept(final Direction direction) {
        if (this.progress.permits()) {
            this.play = this.play.move(direction);
            this.play.display(
                (tiles, score) -> {
                    this.best = Math.max(this.best, score);
                    this.totals.accept(score, this.best);
                    this.progress.accept(tiles, score);
                }
            );
        }
    }

    @Override
    public void run() {
        this.play = this.play.begin();
        this.totals.accept(0L, this.best);
        this.progress.run();
    }

    @Override
    public void display(final BiConsumer<List<Integer>, Long> screen) {
        this.play.display(screen);
    }

    @Override
    public void resume() {
        this.progress.resume();
        this.play.display(this.progress);
    }
}
