/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
package game;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.List;
import java.util.stream.Collectors;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

/**
 * Checks tile text fitting and contrast without GPU resources, for example mvnw test.
 *
 * @since 0.1
 */
@Execution(ExecutionMode.SAME_THREAD)
final class CaptionTest {

    /**
     * Selects dark text before the layout captures the current font color.
     */
    @Test
    @DisplayName("A low tile uses dark text after a high tile")
    void darkens() {
        final BitmapFont font = this.font();
        final Caption caption = new Caption(font);
        caption.apply(new Tile(8192, 1f, 2f, 1f));
        final int actual = caption.apply(new Tile(2, 0f, 1f, 1f)).colors.get(1);
        font.dispose();
        MatcherAssert.assertThat(
            "A low tile inherited pale text from its predecessor",
            actual, Matchers.equalTo(new Color(0.08f, 0.14f, 0.12f, 1f).toIntBits())
        );
    }

    /**
     * Selects light text for dark high-value tile backgrounds.
     */
    @Test
    @DisplayName("A high tile uses light text after a low tile")
    void lightens() {
        final BitmapFont font = this.font();
        final Caption caption = new Caption(font);
        caption.apply(new Tile(128, 1f, 2f, 1f));
        final int actual = caption.apply(new Tile(16_384, 0f, 1f, 1f)).colors.get(1);
        font.dispose();
        MatcherAssert.assertThat(
            "A high tile inherited dark text from its predecessor",
            actual, Matchers.equalTo(new Color(0.97f, 0.96f, 0.92f, 1f).toIntBits())
        );
    }

    /**
     * Fits one through five digits during a merge pulse.
     */
    @Test
    @DisplayName("Animated labels of every supported length fit their tiles")
    void fits() {
        final BitmapFont font = this.font();
        final Caption caption = new Caption(font);
        final List<Float> actual = List.of(2, 32, 512, 2048, 16_384).stream().map(
            value -> caption.apply(new Tile(value, 1.37f, 2.71f, 1.14f)).width
        ).collect(Collectors.toList());
        font.dispose();
        MatcherAssert.assertThat(
            "An animated label exceeded its padded tile bounds",
            actual, Matchers.everyItem(Matchers.lessThanOrEqualTo(140f * 1.14f * 0.8f + 0.001f))
        );
    }

    // @checkstyle NoJavadocForPrivateMethods (6 lines)
    /**
     * Loads real font measurements after constructing an untextured CPU font.
     *
     * @return Font without owned GPU resources
     */
    private BitmapFont font() {
        final BitmapFont font = new BitmapFont(
            new BitmapFont.BitmapFontData(), new TextureRegion(), false
        );
        font.getData().load(new FileHandle("src/main/resources/fonts/digits.fnt"), true);
        return font;
    }
}
