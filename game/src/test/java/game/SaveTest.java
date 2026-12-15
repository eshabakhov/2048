/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Exercises saved sessions through the storage boundary, for example mvnw test.
 *
 * @since 0.1
 */
final class SaveTest {

    /**
     * Restores the completed move including its spawned tile and best result.
     */
    @Test
    @DisplayName("Reload restores the exact completed board, current score and best score")
    void restores() {
        final AtomicReference<String> text = new AtomicReference<>();
        final Save saves = new Save(text::get, text::set);
        final Match match = new Session(
            new Grid(List.of(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0),
            0L, (score, best) -> { }, new Progress((state, score) -> { }), saves
        );
        match.accept(Direction.LEFT);
        final List<String> actual = new ArrayList<>(2);
        saves.get().orElseThrow().restore(
            bound -> {
                throw new IllegalStateException("Restoring must not consume randomness");
            },
            (score, best) -> actual.add(String.format("%d %d", score, best)),
            (state, score) -> { }, saves
        ).display((tiles, score) -> actual.add(tiles.toString()));
        MatcherAssert.assertThat(
            "Reload lost the completed position", actual,
            Matchers.contains("4 4", "[4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]")
        );
    }

    /**
     * Persists restart without discarding the record.
     */
    @Test
    @DisplayName("Reload after restart restores two tiles, zero score and the previous best")
    void restarts() {
        final AtomicReference<String> text = new AtomicReference<>();
        final Save saves = new Save(text::get, text::set);
        final Match match = new Snapshot(
            List.of(4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            4L, 100L, State.ACTIVE, false
        ).restore(bound -> 0, (score, best) -> { }, (state, score) -> { }, saves);
        match.run();
        MatcherAssert.assertThat(
            "Restart was not saved with its record", saves.get().orElseThrow().get(),
            Matchers.is("1;0;100;ACTIVE;false;2;2;0;0;0;0;0;0;0;0;0;0;0;0;0;0")
        );
    }

    /**
     * Retains a pending victory and the later acknowledgement across reloads.
     */
    @Test
    @DisplayName("Reload preserves victory and continuing suppresses repeat victory messages")
    void wins() {
        final AtomicReference<String> text = new AtomicReference<>();
        final Save saves = new Save(text::get, text::set);
        final Match match = new Session(
            new Grid(
                List.of(1024, 1024, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                0L, bound -> 0
            ),
            0L, (score, best) -> { }, new Progress((state, score) -> { }), saves
        );
        match.accept(Direction.LEFT);
        final List<State> actual = new ArrayList<>(3);
        final Match restored = saves.get().orElseThrow().restore(
            bound -> 0, (score, best) -> { }, (state, score) -> actual.add(state), saves
        );
        restored.accept(Direction.RIGHT);
        restored.resume();
        saves.get().orElseThrow().restore(
            bound -> 0, (score, best) -> { }, (state, score) -> actual.add(state), saves
        ).accept(Direction.RIGHT);
        MatcherAssert.assertThat(
            "Reload repeated or forgot victory", actual,
            Matchers.contains(State.WON, State.ACTIVE, State.ACTIVE)
        );
    }

    /**
     * Rejects malformed or unsupported data without preventing a fresh start.
     */
    @Test
    @DisplayName("Missing, corrupt and unsupported saves are ignored")
    void rejects() {
        final String valid = "1;4;4;ACTIVE;false;4;2;0;0;0;0;0;0;0;0;0;0;0;0;0;0";
        final List<Optional<Snapshot>> actual = new ArrayList<>(16);
        for (final String text : List.of(
            "", "broken", "1;4", valid.replaceFirst("1;", "2;"),
            valid.replace(";false;", ";maybe;"), valid.replace(";ACTIVE;", ";UNKNOWN;"),
            valid.replace("1;4;4;", "1;-4;4;"), valid.replace("1;4;4;", "1;8;4;"),
            valid.replace("false;4;2", "false;3;2"), valid.replace("false;4;2", "false;1;2"),
            valid.replace("false;4;2", "false;-2;2"), valid.replace("false;4;2", "false;2048;2"),
            valid.replace("false;", "true;"), valid.concat(";0")
        )) {
            actual.add(new Save(() -> text, ignored -> { }).get());
        }
        actual.add(new Save(() -> null, ignored -> { }).get());
        MatcherAssert.assertThat(
            "Invalid storage prevented fallback", actual,
            Matchers.everyItem(Matchers.is(Optional.empty()))
        );
    }

    /**
     * Contains access failures at both storage operations.
     */
    @Test
    @DisplayName("Denied storage allows moves and restart to continue")
    void tolerates() {
        final Save saves = new Save(
            () -> {
                throw new IllegalStateException("Storage denied");
            },
            text -> {
                throw new IllegalStateException("Storage full");
            }
        );
        final List<String> actual = new ArrayList<>(3);
        actual.add(saves.get().toString());
        final Match match = new Snapshot(
            List.of(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            0L, 0L, State.ACTIVE, false
        ).restore(bound -> 0, (score, best) -> { }, (state, score) -> { }, saves);
        match.accept(Direction.LEFT);
        match.display((tiles, score) -> actual.add(score.toString()));
        match.run();
        match.display((tiles, score) -> actual.add(score.toString()));
        MatcherAssert.assertThat(
            "Storage failure interrupted play", actual, Matchers.contains("Optional.empty", "4", "0")
        );
    }

    /**
     * Restores game over and permits restarting a terminal position.
     */
    @Test
    @DisplayName("Reload restores game over and restart clears the victory flag")
    void loses() {
        final AtomicReference<String> text = new AtomicReference<>();
        final Save saves = new Save(text::get, text::set);
        saves.accept(
            new Snapshot(
                List.of(2048, 2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2, 4, 8, 16, 32),
                2048L, 4096L, State.LOST, true
            )
        );
        final List<String> actual = new ArrayList<>(3);
        final Match match = saves.get().orElseThrow().restore(
            bound -> 0, (score, best) -> { },
            (state, score) -> actual.add(state.toString()), saves
        );
        match.accept(Direction.RIGHT);
        match.run();
        actual.add(saves.get().orElseThrow().get());
        MatcherAssert.assertThat(
            "Restoring game over lost the terminal state or restart data", actual,
            Matchers.contains(
                "LOST", "ACTIVE",
                "1;0;4096;ACTIVE;false;2;2;0;0;0;0;0;0;0;0;0;0;0;0;0;0"
            )
        );
    }

    /**
     * Replaces a corrupt save with a playable new game.
     */
    @Test
    @DisplayName("A fresh game replaces corrupt storage and can be restored")
    void recovers() {
        final AtomicReference<String> text = new AtomicReference<>("corrupt");
        final Save saves = new Save(text::get, text::set);
        final Match match = saves.get().map(
            snapshot -> snapshot.restore(
                bound -> 0, (score, best) -> { }, (state, score) -> { }, saves
            )
        ).orElseGet(
            () -> new Session(
                new Grid(List.of(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0L, bound -> 0),
                0L, (score, best) -> { }, new Progress((state, score) -> { }), saves
            )
        );
        match.run();
        match.accept(Direction.LEFT);
        MatcherAssert.assertThat(
            "The fresh game could not replace invalid storage", saves.get().orElseThrow().get(),
            Matchers.is("1;4;4;ACTIVE;false;4;2;0;0;0;0;0;0;0;0;0;0;0;0;0;0")
        );
    }
}
