/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.Input;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Exercises keyboard and touch events, for example mvnw test.
 *
 * @since 0.1
 */
final class ControlsTest {

    /**
     * The keyboard supports arrows and WASD.
     */
    @Test
    @DisplayName("The keyboard supports arrows and WASD")
    void keys() {
        final List<Direction> actual = new ArrayList<>(8);
        final Controls controls = new Controls(actual::add, 24);
        for (final int key : List.of(
            Input.Keys.LEFT, Input.Keys.A, Input.Keys.RIGHT, Input.Keys.D,
            Input.Keys.UP, Input.Keys.W, Input.Keys.DOWN, Input.Keys.S
        )) {
            controls.keyDown(key);
            controls.keyUp(key);
        }
        MatcherAssert.assertThat(
            "The keyboard mapped a direction incorrectly", actual,
            Matchers.contains(
                Direction.LEFT, Direction.LEFT, Direction.RIGHT, Direction.RIGHT,
                Direction.UP, Direction.UP, Direction.DOWN, Direction.DOWN
            )
        );
    }

    /**
     * Holding a key produces one move until release.
     */
    @Test
    @DisplayName("Holding a key produces one move until release")
    void holds() {
        final List<Direction> actual = new ArrayList<>(2);
        final Controls controls = new Controls(actual::add, 24);
        controls.keyDown(Input.Keys.W);
        controls.keyDown(Input.Keys.W);
        controls.keyUp(Input.Keys.W);
        controls.keyDown(Input.Keys.W);
        MatcherAssert.assertThat(
            "Key repetition produced extra moves", actual, Matchers.contains(Direction.UP, Direction.UP)
        );
    }

    /**
     * Unrelated keys preserve the game.
     */
    @Test
    @DisplayName("Unrelated keys preserve the game")
    void ignores() {
        final List<Direction> actual = new ArrayList<>(1);
        new Controls(actual::add, 24).keyDown(Input.Keys.ESCAPE);
        MatcherAssert.assertThat("An unrelated key moved the board", actual, Matchers.empty());
    }

    /**
     * A completed swipe moves left along its dominant axis.
     */
    @Test
    @DisplayName("A completed swipe moves left along its dominant axis")
    void left() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(120, 120, 0, Input.Buttons.LEFT);
        controls.touchUp(40, 130, 0, Input.Buttons.LEFT);
        MatcherAssert.assertThat(
            "The swipe selected the wrong direction", actual, Matchers.contains(Direction.LEFT)
        );
    }

    /**
     * A completed swipe moves right along its dominant axis.
     */
    @Test
    @DisplayName("A completed swipe moves right along its dominant axis")
    void right() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(120, 120, 0, Input.Buttons.LEFT);
        controls.touchUp(200, 130, 0, Input.Buttons.LEFT);
        MatcherAssert.assertThat(
            "The swipe selected the wrong direction", actual, Matchers.contains(Direction.RIGHT)
        );
    }

    /**
     * A completed swipe moves up along its dominant axis.
     */
    @Test
    @DisplayName("A completed swipe moves up along its dominant axis")
    void up() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(120, 120, 0, Input.Buttons.LEFT);
        controls.touchUp(130, 40, 0, Input.Buttons.LEFT);
        MatcherAssert.assertThat(
            "The swipe selected the wrong direction", actual, Matchers.contains(Direction.UP)
        );
    }

    /**
     * A completed swipe moves down along its dominant axis.
     */
    @Test
    @DisplayName("A completed swipe moves down along its dominant axis")
    void down() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(120, 120, 0, Input.Buttons.LEFT);
        controls.touchUp(130, 200, 0, Input.Buttons.LEFT);
        MatcherAssert.assertThat(
            "The swipe selected the wrong direction", actual, Matchers.contains(Direction.DOWN)
        );
    }

    /**
     * A short gesture preserves the board.
     */
    @Test
    @DisplayName("A short gesture preserves the board")
    void taps() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(100, 100, 0, Input.Buttons.LEFT);
        controls.touchUp(113, 109, 0, Input.Buttons.LEFT);
        MatcherAssert.assertThat("A tap moved the board", actual, Matchers.empty());
    }

    /**
     * Dragging produces a move only when the gesture ends.
     */
    @Test
    @DisplayName("Dragging produces a move only when the gesture ends")
    void waits() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(100, 100, 0, Input.Buttons.LEFT);
        controls.touchDragged(200, 100, 0);
        MatcherAssert.assertThat("An unfinished gesture moved the board", actual, Matchers.empty());
    }

    /**
     * A cancelled gesture preserves the board.
     */
    @Test
    @DisplayName("A cancelled gesture preserves the board")
    void cancels() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(100, 100, 0, Input.Buttons.LEFT);
        controls.touchCancelled(200, 100, 0, Input.Buttons.LEFT);
        controls.touchUp(200, 100, 0, Input.Buttons.LEFT);
        MatcherAssert.assertThat("A cancelled gesture moved the board", actual, Matchers.empty());
    }

    /**
     * A completed swipe produces exactly one move.
     */
    @Test
    @DisplayName("A completed swipe produces exactly one move")
    void finishes() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(100, 100, 0, Input.Buttons.LEFT);
        controls.touchUp(200, 100, 0, Input.Buttons.LEFT);
        controls.touchUp(200, 100, 0, Input.Buttons.LEFT);
        MatcherAssert.assertThat(
            "A completed gesture moved twice", actual, Matchers.contains(Direction.RIGHT)
        );
    }

    /**
     * Losing focus releases pressed keys and cancels gestures.
     */
    @Test
    @DisplayName("Losing focus releases pressed keys and cancels gestures")
    void resets() {
        final List<Direction> actual = new ArrayList<>(2);
        final Controls controls = new Controls(actual::add, 24);
        controls.keyDown(Input.Keys.LEFT);
        controls.touchDown(100, 100, 0, Input.Buttons.LEFT);
        controls.run();
        controls.touchUp(200, 100, 0, Input.Buttons.LEFT);
        controls.keyDown(Input.Keys.LEFT);
        MatcherAssert.assertThat(
            "Focus loss retained stale input", actual, Matchers.contains(Direction.LEFT, Direction.LEFT)
        );
    }

    /**
     * Completes an accepted keyboard move through the real game model.
     */
    @Test
    @DisplayName("A key press advances the actual game and creates its new tile")
    void advances() {
        final AtomicReference<Play> play = new AtomicReference<>(
            new Grid(List.of(0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0)
        );
        final Controls controls = new Controls(
            direction -> play.updateAndGet(current -> current.move(direction)), 24
        );
        controls.keyDown(Input.Keys.LEFT);
        final List<Integer> actual = new ArrayList<>(16);
        play.get().display((tiles, score) -> actual.addAll(tiles));
        MatcherAssert.assertThat(
            "The key press failed to advance the game",
            actual, Matchers.contains(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        );
    }

    /**
     * Accepts gestures at the configured distance boundary.
     */
    @Test
    @DisplayName("A gesture at the minimum distance produces a move")
    void boundary() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(100, 100, 0, Input.Buttons.LEFT);
        controls.touchUp(124, 100, 0, Input.Buttons.LEFT);
        MatcherAssert.assertThat(
            "The minimum swipe was ignored", actual, Matchers.contains(Direction.RIGHT)
        );
    }

    /**
     * Ignores additional pointers during a primary gesture.
     */
    @Test
    @DisplayName("An additional finger cannot move the board")
    void fingers() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, 24);
        controls.touchDown(100, 100, 0, Input.Buttons.LEFT);
        controls.touchDown(100, 100, 1, Input.Buttons.LEFT);
        controls.touchUp(250, 100, 1, Input.Buttons.LEFT);
        MatcherAssert.assertThat(
            "An additional finger triggered a move", actual, Matchers.empty()
        );
    }

    /**
     * Ignores text events including non-ASCII input.
     */
    @Test
    @DisplayName("Typing non-ASCII text preserves the board")
    void types() {
        final List<Direction> actual = new ArrayList<>(1);
        new Controls(actual::add, 24).keyTyped('Ж');
        MatcherAssert.assertThat("Typing text moved the board", actual, Matchers.empty());
    }

    /**
     * Preserves the logical swipe threshold when physical pixels increase.
     */
    @Test
    @DisplayName("Dense screens ignore gestures shorter than the scaled threshold")
    void density() {
        final List<Direction> actual = new ArrayList<>(1);
        final Controls controls = new Controls(actual::add, () -> 73);
        controls.touchDown(173, 257, 0, Input.Buttons.LEFT);
        controls.touchUp(221, 257, 0, Input.Buttons.LEFT);
        MatcherAssert.assertThat(
            "A short gesture moved the board on a dense screen", actual, Matchers.empty()
        );
    }
}
