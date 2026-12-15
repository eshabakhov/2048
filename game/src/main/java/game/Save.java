/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Best-effort persistence, for example new Save(reader, writer).get().
 * Storage access stays inside the guarded operations, including storage acquisition.
 * Runtime failures at this boundary include browser security and quota exceptions.
 *
 * @since 0.1
 */
@SuppressWarnings("PMD.AvoidCatchingGenericException")
final class Save implements Supplier<Optional<Snapshot>>, Consumer<Snapshot> {

    /**
     * Stored text source.
     */
    private final Supplier<String> source;

    /**
     * Stored text destination.
     */
    private final Consumer<String> destination;

    /**
     * Encapsulates the storage boundary.
     *
     * @param source Stored text source
     * @param destination Stored text destination
     */
    Save(final Supplier<String> source, final Consumer<String> destination) {
        this.source = source;
        this.destination = destination;
    }

    @Override
    public Optional<Snapshot> get() {
        Optional<Snapshot> result = Optional.empty();
        try {
            final String text = this.source.get();
            if (text != null) {
                final String[] fields = text.split(";", -1);
                if (fields.length == 21 && "1".equals(fields[0])
                    && ("true".equals(fields[4]) || "false".equals(fields[4]))) {
                    final Snapshot snapshot = new Snapshot(
                        Arrays.stream(fields, 5, 21).map(Integer::valueOf)
                            .collect(Collectors.toList()),
                        Long.parseLong(fields[1]), Long.parseLong(fields[2]),
                        State.valueOf(fields[3]), Boolean.parseBoolean(fields[4])
                    );
                    snapshot.get();
                    result = Optional.of(snapshot);
                }
            }
        // @checkstyle IllegalCatch (1 line)
        } catch (final RuntimeException ignored) {
            // Unavailable storage and invalid saves both start a fresh game.
        }
        return result;
    }

    @Override
    public void accept(final Snapshot snapshot) {
        try {
            this.destination.accept(snapshot.get());
        // @checkstyle IllegalCatch (1 line)
        } catch (final RuntimeException ignored) {
            // A denied or full storage must not interrupt gameplay.
        }
    }
}
