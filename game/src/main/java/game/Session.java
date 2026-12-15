/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * A session with a best result, for example new Session(play, 0L, scores).
 * Restart retains the best result, and completed positions can be saved.
 *
 * @since 0.1
 */
final class Session implements Match {

    /**
     * Current immutable position.
     */
    private Play play;

    /**
     * Highest score across restored and current games.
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
     * Completed snapshot destination.
     */
    private final Consumer<Snapshot> saves;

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
        this(play, best, totals, progress, snapshot -> { });
    }

    /**
     * Encapsulates a session and its persistence destination.
     *
     * @param play Initial position
     * @param best Previous best score
     * @param totals Score destination
     * @param progress Victory and loss transitions
     * @param saves Snapshot destination
     */
    Session(
        final Play play, final long best, final BiConsumer<Long, Long> totals,
        final Lifecycle progress, final Consumer<Snapshot> saves
    ) {
        this.play = play;
        this.best = best;
        this.totals = totals;
        this.progress = progress;
        this.saves = saves;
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
            this.save();
        }
    }

    @Override
    public void run() {
        this.play = this.play.begin();
        this.totals.accept(0L, this.best);
        this.progress.run();
        this.save();
    }

    @Override
    public void display(final BiConsumer<List<Integer>, Long> screen) {
        this.play.display(screen);
    }

    @Override
    public void resume() {
        this.progress.resume();
        this.play.display(this.progress);
        this.save();
    }

    // @checkstyle NoJavadocForPrivateMethods (4 lines)
    /**
     * Saves the complete current position.
     */
    private void save() {
        this.play.display(
            (tiles, score) -> this.saves.accept(
                new Snapshot(
                    tiles, score, this.best, this.progress.phase(), this.progress.reached()
                )
            )
        );
    }
}
