/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

/**
 * Traversal of a square board, for example direction.index(0, 1).
 *
 * @since 0.1
 */
@FunctionalInterface
interface Layout {

    /**
     * Locates a cell when traversing from the movement edge.
     *
     * @param line Row or column number
     * @param cell Distance from the edge
     * @return Row-major cell index
     */
    int index(int line, int cell);
}
