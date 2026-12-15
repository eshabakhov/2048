/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.github.xpenatan.gdx.teavm.backends.web.WebApplication;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration;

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

    // @checkstyle NoJavadocForOverriddenMethods disable
    /**
     * Starts the libGDX lifecycle in the configured canvas.
     */
    @Override
    public void run() {
        new WebApplication(new Board(), this.config);
    }
    // @checkstyle NoJavadocForOverriddenMethods enable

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
