/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.function.BooleanSupplier;

/**
 * Session states and their move policy, for example State.ACTIVE.getAsBoolean().
 *
 * @since 0.1
 */
enum State implements BooleanSupplier {

    /**
     * Ordinary gameplay.
     */
    ACTIVE(true),

    /**
     * Victory awaiting acknowledgement.
     */
    WON(false),

    /**
     * Game over awaiting restart.
     */
    LOST(false);

    /**
     * Whether a state accepts moves.
     */
    private final boolean playable;

    /**
     * Encapsulates the input policy.
     *
     * @param playable Whether moves are accepted
     */
    State(final boolean playable) {
        this.playable = playable;
    }

    @Override
    public boolean getAsBoolean() {
        return this.playable;
    }
}
