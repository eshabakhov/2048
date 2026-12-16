/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import org.teavm.jso.browser.Window;
import org.teavm.jso.core.JSString;

/**
 * Browser lifecycle notification, for example new Signal("game-ready").run().
 *
 * @since 0.1
 */
final class Signal implements Runnable {

    /**
     * Event name.
     */
    private final String name;

    /**
     * Encapsulates a lifecycle event name.
     *
     * @param name Event name
     */
    Signal(final String name) {
        this.name = name;
    }

    @Override
    public void run() {
        Window.current().postMessage(
            JSString.valueOf(String.format("2048:%s", this.name)),
            Window.current().getLocation().getFullURL()
        );
    }
}
