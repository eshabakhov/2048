/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package distribution;

import com.badlogic.gdx.Files.FileType;
import com.github.xpenatan.gdx.teavm.backends.shared.config.AssetFileHandle;
import com.github.xpenatan.gdx.teavm.backends.shared.config.builder.TeaBuilder;
import com.github.xpenatan.gdx.teavm.backends.web.config.backend.WebBackend;
import game.Web;
import java.io.File;
import org.teavm.vm.TeaVMOptimizationLevel;

/**
 * Builds the static browser application during Maven packaging.
 *
 * @since 0.1
 */
public final class Browser implements Runnable {

    /**
     * Output directory.
     */
    private final File destination;

    /**
     * Encapsulates the build destination, for example new Browser(path).run().
     *
     * @param destination Output directory
     */
    Browser(final File destination) {
        this.destination = destination;
    }

    /**
     * Compiles the game and copies the libGDX runtime assets.
     *
     * @param arguments Output directory
     */
    public static void main(final String... arguments) {
        new Browser(new File(arguments[0])).run();
    }

    @Override
    public void run() {
        new TeaBuilder(new WebBackend().setGenerateIndexHtml(false))
            .addAssets(new AssetFileHandle("com/badlogic/gdx/utils", FileType.Classpath))
            .setMainClass(Web.class.getName())
            .setOutputName("app")
            .setOptimizationLevel(TeaVMOptimizationLevel.ADVANCED)
            .setObfuscated(true)
            .build(this.destination);
    }
}
