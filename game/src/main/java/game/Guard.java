/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

/**
 * External pause boundary, for example new Guard(match, enabled).
 * Display remains available while moves, restart and continue are suspended.
 *
 * @since 0.1
 */
final class Guard implements Match {

    /**
     * Authoritative session.
     */
    private final Match match;

    /**
     * External permission to interact.
     */
    private final BooleanSupplier enabled;

    /**
     * Encapsulates a match and an external input policy.
     *
     * @param match Authoritative session
     * @param enabled External input policy
     */
    Guard(final Match match, final BooleanSupplier enabled) {
        this.match = match;
        this.enabled = enabled;
    }

    @Override
    public void accept(final Direction direction) {
        if (this.enabled.getAsBoolean()) {
            this.match.accept(direction);
        }
    }

    @Override
    public void run() {
        if (this.enabled.getAsBoolean()) {
            this.match.run();
        }
    }

    @Override
    public void resume() {
        if (this.enabled.getAsBoolean()) {
            this.match.resume();
        }
    }

    @Override
    public void display(final BiConsumer<List<Integer>, Long> screen) {
        this.match.display(screen);
    }
}
