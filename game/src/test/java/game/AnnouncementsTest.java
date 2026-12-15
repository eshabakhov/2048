/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.List;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Exercises outcome notifications at animation boundaries, for example mvnw test.
 *
 * @since 0.1
 */
final class AnnouncementsTest {

    /**
     * Reveals victory only when the winning move has finished on screen.
     */
    @Test
    @DisplayName("The victory panel waits for the full winning animation")
    void waits() {
        final List<String> actual = new ArrayList<>(3);
        final Announcements messages = new Announcements(
            (state, score) -> actual.add(String.format("%s %d", state, score))
        );
        final Animation animation = new Animation(
            new Session(
                new Grid(
                    List.of(1024, 1024, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                    0L, bound -> 0
                ),
                0L, (score, best) -> { }, new Progress(messages)
            ),
            messages
        );
        animation.accept(Direction.LEFT);
        animation.update(0.25);
        actual.add("before completion");
        animation.update(1.0);
        animation.finish();
        animation.resume();
        MatcherAssert.assertThat(
            "Victory appeared early, repeated or could not be continued", actual,
            Matchers.contains("before completion", "WON 2048", "ACTIVE 2048")
        );
    }

    /**
     * Discards pending victory when restarting before the move is visible.
     */
    @Test
    @DisplayName("Restart replaces a pending victory notification with the active game")
    void restarts() {
        final List<State> actual = new ArrayList<>(1);
        final Announcements messages = new Announcements((state, score) -> actual.add(state));
        messages.accept(State.WON, 2048L);
        messages.accept(State.ACTIVE, 0L);
        messages.run();
        messages.run();
        MatcherAssert.assertThat(
            "An obsolete notification survived restart", actual, Matchers.contains(State.ACTIVE)
        );
    }
}
