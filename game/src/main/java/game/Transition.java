/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Movement, merge pulse, then spawn, for example transition.frame(0.06).
 * All times are seconds and all positions use logical board coordinates.
 *
 * @since 0.1
 */
final class Transition {

    /**
     * Original tile routes.
     */
    private final List<Motion> routes;

    /**
     * Settled board before spawning.
     */
    private final List<Integer> settled;

    /**
     * Completed model board including the new tile.
     */
    private final List<Integer> completed;

    /**
     * Encapsulates the model's move plan and completed position.
     *
     * @param routes Original tile routes
     * @param settled Board after merging
     * @param completed Completed model board
     */
    Transition(
        final List<Motion> routes, final List<Integer> settled, final List<Integer> completed
    ) {
        this.routes = new ArrayList<>(routes);
        this.settled = new ArrayList<>(settled);
        this.completed = new ArrayList<>(completed);
    }

    /**
     * Measures the complete sequence, omitting the pulse when nothing merged.
     *
     * @return Duration in seconds
     */
    double duration() {
        double result = 0.22;
        if (this.routes.size() > this.settled.stream().filter(value -> value > 0).count()) {
            result += 0.10;
        }
        return result;
    }

    /**
     * Produces a frame without mutating the model or consuming randomness.
     *
     * @param elapsed Elapsed seconds
     * @return Visible tiles
     */
    List<Tile> frame(final double elapsed) {
        final List<Tile> result = new ArrayList<>(16);
        if (elapsed < 0.12) {
            final double fraction = Math.max(0.0, elapsed / 0.12);
            for (final Motion route : this.routes) {
                result.add(route.at(fraction * fraction * (3.0 - 2.0 * fraction)));
            }
        } else {
            result.addAll(this.arrival(elapsed));
        }
        return result;
    }

    private List<Tile> arrival(final double elapsed) {
        final List<Tile> result = new ArrayList<>(16);
        final double spawn = this.duration() - 0.10;
        final List<Integer> targets = new ArrayList<>(16);
        for (final Motion route : this.routes) {
            targets.add(route.target());
        }
        for (int cell = 0; cell < 16; ++cell) {
            float scale = 1f;
            if (elapsed < spawn && Collections.frequency(targets, cell) == 2) {
                scale += (float) (0.14 * Math.sin(Math.PI * (elapsed - 0.12) / 0.10));
            }
            if (this.settled.get(cell) > 0) {
                result.add(
                    new Tile(this.settled.get(cell), cell % 4, Math.floorDiv(cell, 4), scale)
                );
            } else if (elapsed > spawn && this.completed.get(cell) > 0) {
                final double fraction = Math.min(1.0, (elapsed - spawn) / 0.10);
                result.add(
                    new Tile(
                        this.completed.get(cell), cell % 4, Math.floorDiv(cell, 4),
                        (float) (1.0 - (1.0 - fraction) * (1.0 - fraction))
                    )
                );
            }
        }
        return result;
    }
}
