/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.github.xpenatan.gdx.teavm.backends.web.WebApplication;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration;
import java.util.Collections;
import java.util.Random;
import java.util.function.BiConsumer;
import org.teavm.jso.browser.Storage;
import org.teavm.jso.dom.html.HTMLDocument;

/**
 * Starts the game in the HTML canvas. TeaVM invokes Web.main on page load.
 *
 * @since 0.1
 */
public final class Web implements Runnable {

    /**
     * Browser configuration.
     */
    private final WebApplicationConfiguration config;

    /**
     * Encapsulates the browser configuration, for example new Web(config).run().
     *
     * @param config Browser configuration
     */
    Web(final WebApplicationConfiguration config) {
        this.config = config;
    }

    @Override
    public void run() {
        final HTMLDocument document = HTMLDocument.current();
        final Save saves = new Save(
            () -> Storage.getLocalStorage().getItem("2048.progress"),
            text -> Storage.getLocalStorage().setItem("2048.progress", text)
        );
        final BiConsumer<Long, Long> totals = (score, best) -> {
            document.getElementById("score").setTextContent(Long.toString(score));
            document.getElementById("best").setTextContent(Long.toString(best));
        };
        final Match match = saves.get().map(
            snapshot -> snapshot.restore(new Random()::nextInt, totals, new Notice(document), saves)
        ).orElseGet(
            () -> {
                final Match fresh = new Session(
                    new Grid(Collections.nCopies(16, 0), 0L, new Random()::nextInt),
                    0L, totals, new Progress(new Notice(document)), saves
                );
                fresh.run();
                return fresh;
            }
        );
        final Board board = new Board(match);
        new WebApplication(board, this.config);
        document.getElementById("restart").addEventListener("click", event -> board.run());
        document.getElementById("again").addEventListener("click", event -> board.run());
        document.getElementById("continue").addEventListener(
            "click", event -> {
                board.resume();
                match.resume();
            }
        );
    }

    /**
     * Starts libGDX with the same logical resolution on desktop and mobile.
     *
     * @param arguments Browser launch arguments
     */
    public static void main(final String... arguments) {
        final WebApplicationConfiguration config = new WebApplicationConfiguration("board");
        config.width = 640;
        config.height = 640;
        new Web(config).run();
    }
}
