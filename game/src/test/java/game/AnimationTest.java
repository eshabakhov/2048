/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Checks visual frames against committed game states, for example mvnw test.
 *
 * @since 0.1
 */
final class AnimationTest {

    /**
     * Moves both original tiles into a merge before showing the new value.
     */
    @Test
    @DisplayName("Moving tiles retain their original values and interpolate between cells")
    void moves() {
        final Animation animation = this.animation();
        animation.accept(Direction.LEFT);
        animation.update(0.06);
        MatcherAssert.assertThat(
            "The movement skipped original tiles or used incorrect coordinates",
            this.frame(animation),
            Matchers.contains("2:16:16:140", "2:172:16:140", "4:328:16:140")
        );
    }

    /**
     * Pulses only the merged tile and delays spawning.
     */
    @Test
    @DisplayName("A merge pulse follows movement and precedes spawning")
    void merges() {
        final Animation animation = this.animation();
        animation.accept(Direction.LEFT);
        animation.update(0.17);
        MatcherAssert.assertThat(
            "The merge pulse changed an unmerged tile or showed the new tile too early",
            this.frame(animation), Matchers.contains("4:6:6:160", "4:172:16:140")
        );
    }

    /**
     * Grows the new tile after movement and merging are over.
     */
    @Test
    @DisplayName("The new tile grows after existing tiles finish moving and merging")
    void spawns() {
        final Animation animation = this.animation();
        animation.accept(Direction.LEFT);
        animation.update(0.27);
        MatcherAssert.assertThat(
            "The new tile did not grow separately from the completed merge",
            this.frame(animation),
            Matchers.contains("4:16:16:140", "4:172:16:140", "2:346:34:105")
        );
    }

    /**
     * Reconciles every direction against the model after the transition.
     */
    @Test
    @DisplayName("Every completed animation exactly matches the committed game model")
    void settles() {
        final List<List<Integer>> actual = new ArrayList<>(4);
        final List<List<Integer>> expected = new ArrayList<>(4);
        for (final Direction direction : Direction.values()) {
            final Animation animation = this.animation();
            animation.accept(direction);
            animation.update(1.0);
            actual.add(this.cells(animation));
            animation.display((tiles, score) -> expected.add(new ArrayList<>(tiles)));
        }
        MatcherAssert.assertThat(
            "Animation diverged from the model", actual, Matchers.is(expected)
        );
    }

    /**
     * Prevents repeated input from generating additional moves during a transition.
     */
    @Test
    @DisplayName("Rapid inputs cannot change the active move, score or saved board")
    void serializes() {
        final List<Long> scores = new ArrayList<>(2);
        final List<String> saves = new ArrayList<>(2);
        final Animation animation = new Animation(
            new Session(
                new Grid(
                    List.of(2, 0, 2, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0
                ),
                0L, (score, best) -> scores.add(score), new Progress((state, score) -> { }),
                snapshot -> saves.add(snapshot.get())
            ),
            () -> { }
        );
        animation.accept(Direction.LEFT);
        for (int input = 0; input < 100; ++input) {
            animation.accept(Direction.RIGHT);
        }
        animation.update(1.0);
        animation.accept(Direction.LEFT);
        animation.update(1.0);
        MatcherAssert.assertThat(
            "Input overlapped or duplicated moves",
            List.of(scores.toString(), saves.size(), this.cells(animation)),
            Matchers.contains(
                "[4, 12]", 2, List.of(8, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            )
        );
    }

    /**
     * Uses elapsed seconds rather than the number of frames.
     */
    @Test
    @DisplayName("Different frame rates produce the same intermediate and final frame")
    void times() {
        final List<List<String>> actual = new ArrayList<>(6);
        for (final int frames : List.of(1, 6, 12)) {
            final Animation animation = this.animation();
            animation.accept(Direction.LEFT);
            for (int frame = 0; frame < frames; ++frame) {
                animation.update(0.06 / frames);
            }
            actual.add(this.frame(animation));
            animation.update(0.30);
            actual.add(this.frame(animation));
        }
        MatcherAssert.assertThat(
            "Frame count affected the animation", actual,
            Matchers.contains(
                actual.get(0), actual.get(1), actual.get(0), actual.get(1),
                actual.get(0), actual.get(1)
            )
        );
    }

    /**
     * Finishes safely at any animation phase without changing the saved model.
     */
    @Test
    @DisplayName("Pause and resize completion preserves the committed board and score")
    void interrupts() {
        final List<List<Integer>> actual = new ArrayList<>(3);
        for (final double elapsed : List.of(0.04, 0.17, 0.27)) {
            final Animation animation = this.animation();
            animation.accept(Direction.LEFT);
            animation.update(elapsed);
            animation.finish();
            animation.update(10.0);
            actual.add(this.cells(animation));
        }
        MatcherAssert.assertThat(
            "Finishing a transition retained a partial frame", actual,
            Matchers.everyItem(
                Matchers.is(List.of(4, 4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
            )
        );
    }

    /**
     * Cancels stale visual tiles when restarting mid-move.
     */
    @Test
    @DisplayName("Restart during animation immediately shows a fresh game and retains the best")
    void restarts() {
        final Animation animation = this.animation();
        animation.accept(Direction.LEFT);
        animation.update(0.06);
        animation.run();
        animation.update(1.0);
        MatcherAssert.assertThat(
            "Restart left the previous move on screen", this.frame(animation),
            Matchers.contains("2:16:16:140", "2:172:16:140")
        );
    }

    /**
     * Avoids delaying the next input after an unchanged move.
     */
    @Test
    @DisplayName("Unchanged moves do not start an animation or consume randomness")
    void unchanged() {
        final Animation animation = new Animation(
            new Session(
                new Grid(
                    List.of(2, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L,
                    bound -> 0
                ),
                0L, (score, best) -> { }
            ),
            () -> { }
        );
        animation.accept(Direction.LEFT);
        animation.accept(Direction.DOWN);
        animation.finish();
        MatcherAssert.assertThat(
            "An unchanged move blocked the next command", this.cells(animation),
            Matchers.is(List.of(2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 4, 0, 0))
        );
    }

    /**
     * Restores a complete saved move even when the visual transition was interrupted.
     */
    @Test
    @DisplayName("Reload during movement restores the completed move rather than a partial frame")
    void reloads() {
        final AtomicReference<String> text = new AtomicReference<>();
        final Save saves = new Save(text::get, text::set);
        final Animation animation = new Animation(
            new Session(
                new Grid(
                    List.of(2, 0, 2, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0
                ),
                0L, (score, best) -> { }, new Progress((state, score) -> { }), saves
            ),
            () -> { }
        );
        animation.accept(Direction.LEFT);
        animation.update(0.03);
        MatcherAssert.assertThat(
            "Reload restored an incomplete animated position",
            this.cells(
                new Animation(
                    saves.get().orElseThrow().restore(
                        bound -> 0, (score, best) -> { }, (state, score) -> { }, saves
                    ),
                    () -> { }
                )
            ),
            Matchers.is(List.of(4, 4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        );
    }

    /**
     * Interpolates vertical movement in the same logical coordinates as horizontal moves.
     */
    @Test
    @DisplayName("Vertical movement interpolates rows without changing columns")
    void vertical() {
        final Animation animation = this.animation();
        animation.accept(Direction.DOWN);
        animation.update(0.06);
        MatcherAssert.assertThat(
            "Vertical movement used incorrect board coordinates", this.frame(animation),
            Matchers.contains("2:16:250:140", "2:328:250:140", "4:484:250:140")
        );
    }

    /**
     * Omits the merge stage for moves that only slide.
     */
    @Test
    @DisplayName("A move without merges starts spawning immediately after sliding")
    void slides() {
        final Animation animation = this.animation();
        animation.accept(Direction.DOWN);
        animation.update(0.17);
        MatcherAssert.assertThat(
            "An unmerged move delayed spawning or pulsed existing tiles", this.frame(animation),
            Matchers.contains(
                "2:34:34:105", "2:16:484:140", "2:328:484:140", "4:484:484:140"
            )
        );
    }

    private Animation animation() {
        return new Animation(
            new Session(
                new Grid(
                    List.of(2, 0, 2, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0
                ),
                0L, (score, best) -> { }
            ),
            () -> { }
        );
    }

    private List<String> frame(final Animation animation) {
        final List<String> result = new ArrayList<>(16);
        animation.frame(
            tiles -> {
                for (final Tile tile : tiles) {
                    result.add(
                        String.format(
                            "%d:%d:%d:%d", tile.value(), Math.round(tile.left()),
                            Math.round(tile.top()), Math.round(tile.size())
                        )
                    );
                }
            }
        );
        return result;
    }

    private List<Integer> cells(final Animation animation) {
        final List<Integer> result = new ArrayList<>(Collections.nCopies(16, 0));
        animation.frame(
            tiles -> {
                for (final Tile tile : tiles) {
                    final int column = Math.round((tile.left() - 16f) / 156f);
                    final int row = Math.round((tile.top() - 16f) / 156f);
                    result.set(row * 4 + column, tile.value());
                }
            }
        );
        return result;
    }
}
