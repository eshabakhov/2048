/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Validated version-one save, for example snapshot.get() for browser storage.
 *
 * @since 0.1
 */
final class Snapshot implements Supplier<String> {

    /**
     * Row-major board.
     */
    private final List<Integer> tiles;

    /**
     * Current score.
     */
    private final long score;

    /**
     * Best score.
     */
    private final long best;

    /**
     * Current phase, including a pending victory message.
     */
    private final State phase;

    /**
     * Whether this game has reached 2048.
     */
    private final boolean reached;

    /**
     * Encapsulates a complete save for validation when saving or restoring.
     *
     * @param tiles Board cells
     * @param score Current score
     * @param best Best score
     * @param phase Current phase
     * @param reached Victory flag
     */
    Snapshot(
        final List<Integer> tiles, final long score, final long best,
        final State phase, final boolean reached
    ) {
        this.tiles = new ArrayList<>(tiles);
        this.score = score;
        this.best = best;
        this.phase = phase;
        this.reached = reached;
    }

    @Override
    public String get() {
        this.validate();
        return String.format(
            "1;%d;%d;%s;%s;%s", this.score, this.best, this.phase, this.reached,
            this.tiles.stream().map(String::valueOf).collect(Collectors.joining(";"))
        );
    }

    /**
     * Restores the exact position and its visible scores and outcome.
     *
     * @param random Random choices for future moves
     * @param totals Score destination
     * @param messages Outcome destination
     * @param saves Future snapshot destination
     * @return Restored session
     */
    // @checkstyle ParameterNumber (1 line)
    Match restore(
        final IntUnaryOperator random, final BiConsumer<Long, Long> totals,
        final BiConsumer<State, Long> messages, final Consumer<Snapshot> saves
    ) {
        this.validate();
        totals.accept(this.score, this.best);
        messages.accept(this.phase, this.score);
        return new Session(
            new Grid(this.tiles, this.score, random), this.best, totals,
            new Progress(messages, this.phase, this.reached, this.score), saves
        );
    }

    // @checkstyle NoJavadocForPrivateMethods (4 lines)
    /**
     * Rejects corrupt data before saving or restoring a position.
     */
    private void validate() {
        if (this.tiles.size() != 16 || this.tiles.stream().anyMatch(
            value -> value != 0 && (value < 2 || Integer.bitCount(value) != 1)
        ) || this.tiles.stream().filter(value -> value > 0).count() < 2) {
            throw new IllegalArgumentException("Invalid saved board");
        }
        if (this.score < 0L || this.best < this.score) {
            throw new IllegalArgumentException("Invalid saved scores");
        }
        if (!this.consistent()) {
            throw new IllegalArgumentException("Invalid saved phase");
        }
    }

    // @checkstyle NoJavadocForPrivateMethods (6 lines)
    /**
     * Checks the saved lifecycle against the board.
     *
     * @return Whether phase and victory agree with the tiles
     */
    private boolean consistent() {
        return this.reached == this.tiles.stream().anyMatch(value -> value >= 2048)
            && new Outcome(this.tiles).apply(this.reached && this.phase != State.WON) == this.phase;
    }
}
