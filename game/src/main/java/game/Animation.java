/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Serializes input against visual moves, for example animation.update(deltaSeconds).
 * The underlying session commits and saves once before its visual transition starts.
 * Further moves are ignored until the animation finishes; restart always takes effect.
 *
 * @since 0.1
 */
final class Animation implements Match {

    /**
     * Authoritative session.
     */
    private final Match match;

    /**
     * Notifications to publish when the screen catches up with the model.
     */
    private final Runnable settled;

    /**
     * Active transition, absent while idle.
     */
    private final List<Transition> transitions;

    /**
     * Accumulated elapsed seconds.
     */
    private double elapsed;

    /**
     * Encapsulates a session and deferred notifications.
     *
     * @param match Authoritative session
     * @param settled Completion notification
     */
    Animation(final Match match, final Runnable settled) {
        this.match = match;
        this.settled = settled;
        this.transitions = new ArrayList<>(1);
        this.elapsed = 0.0;
    }

    @Override
    public void accept(final Direction direction) {
        if (this.transitions.isEmpty()) {
            final List<Integer> before = new ArrayList<>(16);
            this.match.display((tiles, score) -> before.addAll(tiles));
            this.match.accept(direction);
            this.match.display(
                (tiles, score) -> {
                    if (before.equals(tiles)) {
                        this.settled.run();
                    } else {
                        final Slide slide = new Slide(before, direction);
                        this.transitions.add(
                            slide.apply(
                                (cells, points) -> new Transition(slide.get(), cells, tiles)
                            )
                        );
                        this.elapsed = 0.0;
                    }
                }
            );
        }
    }

    @Override
    public void run() {
        this.transitions.clear();
        this.match.run();
        this.settled.run();
    }

    @Override
    public void resume() {
        this.finish();
        this.match.resume();
        this.settled.run();
    }

    @Override
    public void display(final BiConsumer<List<Integer>, Long> screen) {
        this.match.display(screen);
    }

    /**
     * Advances by elapsed time, preserving duration across frame rates.
     *
     * @param seconds Elapsed seconds since the last frame
     */
    void update(final double seconds) {
        if (!this.transitions.isEmpty()) {
            this.elapsed += Math.max(0.0, seconds);
            if (this.elapsed >= this.transitions.get(0).duration()) {
                this.finish();
            }
        }
    }

    /**
     * Draws a transition frame or the exact completed board while idle.
     *
     * @param screen Visible tile destination
     */
    void frame(final Consumer<List<Tile>> screen) {
        if (this.transitions.isEmpty()) {
            this.match.display(
                (tiles, score) -> {
                    final List<Tile> result = new ArrayList<>(16);
                    for (int cell = 0; cell < tiles.size(); ++cell) {
                        if (tiles.get(cell) > 0) {
                            result.add(
                                new Tile(tiles.get(cell), cell % 4, Math.floorDiv(cell, 4), 1f)
                            );
                        }
                    }
                    screen.accept(result);
                }
            );
        } else {
            screen.accept(this.transitions.get(0).frame(this.elapsed));
        }
    }

    /**
     * Completes the visual move on pause, focus change, or resize.
     */
    void finish() {
        this.transitions.clear();
        this.elapsed = 0.0;
        this.settled.run();
    }
}
