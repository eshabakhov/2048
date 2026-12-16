/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

/**
 * Keyboard and swipe controls, for example new Controls(game::move, 24).
 * Coordinates and the minimum distance use the same units as libGDX pointer events.
 *
 * @since 0.1
 */
final class Controls implements InputProcessor, Runnable {

    /**
     * Completed moves.
     */
    private final Consumer<Direction> moves;

    /**
     * Minimum distance along the dominant axis.
     */
    private final IntSupplier distance;

    /**
     * Currently held keyboard buttons.
     */
    private final Set<Integer> held;

    /**
     * Starting position of the primary pointer.
     */
    private final Map<Integer, List<Integer>> origins;

    /**
     * Encapsulates a move destination and swipe threshold.
     *
     * @param moves Move destination
     * @param distance Minimum swipe distance
     */
    Controls(final Consumer<Direction> moves, final int distance) {
        this(moves, () -> distance);
    }

    /**
     * Encapsulates a threshold that follows the current drawing buffer resolution.
     *
     * @param moves Move destination
     * @param distance Minimum swipe distance in current pointer units
     */
    Controls(final Consumer<Direction> moves, final IntSupplier distance) {
        this.moves = moves;
        this.distance = distance;
        this.held = new HashSet<>(8);
        this.origins = new HashMap<>(1);
    }

    @Override
    public boolean keyDown(final int key) {
        return switch (key) {
            case Input.Keys.LEFT, Input.Keys.A -> this.press(key, Direction.LEFT);
            case Input.Keys.RIGHT, Input.Keys.D -> this.press(key, Direction.RIGHT);
            case Input.Keys.UP, Input.Keys.W -> this.press(key, Direction.UP);
            case Input.Keys.DOWN, Input.Keys.S -> this.press(key, Direction.DOWN);
            default -> false;
        };
    }

    @Override
    public boolean keyUp(final int key) {
        return this.held.remove(key);
    }

    @Override
    public boolean keyTyped(final char character) {
        return false;
    }

    @Override
    public boolean touchDown(final int column, final int row, final int pointer, final int button) {
        final boolean accepted = pointer == 0 && button == Input.Buttons.LEFT;
        if (accepted) {
            this.origins.put(pointer, List.of(column, row));
        }
        return accepted;
    }

    @Override
    public boolean touchUp(final int column, final int row, final int pointer, final int button) {
        final boolean accepted = button == Input.Buttons.LEFT && this.origins.containsKey(pointer);
        if (accepted) {
            final List<Integer> origin = this.origins.remove(pointer);
            this.swipe(column - origin.get(0), row - origin.get(1));
        }
        return accepted;
    }

    @Override
    public boolean touchCancelled(
        final int column, final int row, final int pointer, final int button
    ) {
        final boolean accepted = this.origins.containsKey(pointer);
        this.origins.remove(pointer);
        return accepted;
    }

    @Override
    public boolean touchDragged(final int column, final int row, final int pointer) {
        return this.origins.containsKey(pointer);
    }

    @Override
    public boolean mouseMoved(final int column, final int row) {
        return false;
    }

    @Override
    public boolean scrolled(final float horizontal, final float vertical) {
        return false;
    }

    @Override
    public void run() {
        this.held.clear();
        this.origins.clear();
    }

    // @checkstyle NoJavadocForPrivateMethods (8 lines)
    /**
     * Processes the first press of a supported key.
     *
     * @param key Key code
     * @param direction Movement
     * @return Whether the key was consumed
     */
    private boolean press(final int key, final Direction direction) {
        if (this.held.add(key)) {
            this.moves.accept(direction);
        }
        return true;
    }

    // @checkstyle NoJavadocForPrivateMethods (7 lines)
    /**
     * Resolves the dominant axis with horizontal precedence on a tie.
     *
     * @param horizontal Horizontal displacement
     * @param vertical Vertical displacement
     */
    private void swipe(final int horizontal, final int vertical) {
        Direction direction = Direction.DOWN;
        if (Math.abs(horizontal) >= Math.abs(vertical)) {
            direction = Direction.RIGHT;
            if (horizontal < 0) {
                direction = Direction.LEFT;
            }
        } else if (vertical < 0) {
            direction = Direction.UP;
        }
        if (Math.max(Math.abs(horizontal), Math.abs(vertical)) >= this.distance.getAsInt()) {
            this.moves.accept(direction);
        }
    }
}
