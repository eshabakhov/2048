/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.github.xpenatan.gdx.teavm.backends.web.WebApplication;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration;
import java.util.Collections;
import java.util.Random;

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
        new WebApplication(
            new Board(new Grid(Collections.nCopies(16, 0), 0L, new Random()::nextInt).begin()),
            this.config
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
