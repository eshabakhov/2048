/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Board outcome, for example new Outcome(tiles).apply(false) before the first victory.
 *
 * @since 0.1
 */
final class Outcome implements Function<Boolean, State> {

    /**
     * Immutable row-major tile snapshot.
     */
    private final List<Integer> tiles;

    /**
     * Encapsulates the cells to inspect.
     *
     * @param tiles Board cells
     */
    Outcome(final List<Integer> tiles) {
        this.tiles = new ArrayList<>(tiles);
    }

    @Override
    public State apply(final Boolean acknowledged) {
        State result = State.LOST;
        if (!acknowledged && this.tiles.stream().anyMatch(value -> value >= 2048)) {
            result = State.WON;
        } else if (this.tiles.contains(0)) {
            result = State.ACTIVE;
        } else {
            for (int cell = 0; cell < this.tiles.size(); ++cell) {
                if (cell % 4 < 3 && this.tiles.get(cell).equals(this.tiles.get(cell + 1))
                    || cell / 4 < 3 && this.tiles.get(cell).equals(this.tiles.get(cell + 4))) {
                    result = State.ACTIVE;
                }
            }
        }
        return result;
    }
}
