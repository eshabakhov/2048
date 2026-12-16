/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import java.util.function.BiConsumer;
import org.teavm.jso.dom.html.HTMLDocument;

/**
 * Accessible outcome messages, for example new Notice(document).accept(State.WON, score).
 *
 * @since 0.1
 */
final class Notice implements BiConsumer<State, Long> {

    /**
     * Game document.
     */
    private final HTMLDocument document;

    /**
     * Encapsulates the document containing the outcome panel.
     *
     * @param document Game document
     */
    Notice(final HTMLDocument document) {
        this.document = document;
    }

    @Override
    public void accept(final State state, final Long score) {
        if (state == State.ACTIVE) {
            this.document.getElementById("result").setAttribute("hidden", "");
            this.document.getElementById("game").removeAttribute("inert");
            this.document.getElementById("game").removeAttribute("aria-hidden");
            this.document.getElementById("board").focus();
        } else {
            String title = this.document.getBody().getAttribute("data-lost");
            this.document.getElementById("continue").setAttribute("hidden", "");
            if (state == State.WON) {
                title = this.document.getBody().getAttribute("data-won");
                this.document.getElementById("continue").removeAttribute("hidden");
            }
            this.document.getElementById("message").setTextContent(title);
            this.document.getElementById("final").setTextContent(
                String.format(this.document.getBody().getAttribute("data-final"), score)
            );
            this.document.getElementById("game").setAttribute("inert", "");
            this.document.getElementById("game").setAttribute("aria-hidden", "true");
            this.document.getElementById("result").removeAttribute("hidden");
            this.document.getElementById("again").focus();
        }
        this.document.getBody().setAttribute("data-phase", state.name());
        new Signal("game-phase").run();
    }
}
