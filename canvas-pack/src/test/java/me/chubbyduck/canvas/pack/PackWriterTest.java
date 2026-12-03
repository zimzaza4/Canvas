package me.chubbyduck.canvas.pack;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import me.chubbyduck.canvas.pack.internal.PackWriter;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

@NullMarked
final class PackWriterTest {

    private static final List<String> BLUR_PATHS = List.of(
        "assets/minecraft/post_effect/blur.json",
        "assets/minecraft/textures/gui/inworld_menu_background.png"
    );

    private static final List<String> WARNING_PATHS = List.of(
        "assets/minecraft/textures/gui/sprites/dialog/warning_button.png",
        "assets/minecraft/textures/gui/sprites/dialog/warning_button_disabled.png",
        "assets/minecraft/textures/gui/sprites/dialog/warning_button_highlighted.png"
    );

    @Test
    void defaultOptionsIncludeLegacyShaderAndBundledDialogAssets() {
        final Map<String, byte[]> files = PackWriter.write(PackOptions.DEFAULT, List.of());
        final String meta = new String(files.get("pack.mcmeta"), StandardCharsets.UTF_8);

        assertTrue(meta.contains("\"supported_formats\": [63, 97]"));
        assertTrue(meta.contains("\"formats\": [63, 64]"));
        assertTrue(meta.contains("\"directory\": \"canvas_focus_63\""));
        assertTrue(files.containsKey("canvas_focus_63/assets/minecraft/shaders/core/gui.fsh"));
        assertTrue(files.containsKey("canvas_focus_69/assets/minecraft/shaders/core/gui.fsh"));
        assertTrue(files.containsKey("canvas_focus_75/assets/minecraft/shaders/core/gui.fsh"));
        assertTrue(files.containsKey("canvas_focus_97/assets/minecraft/shaders/core/gui.fsh"));

        final String shader1216 = new String(
            files.get("canvas_focus_63/assets/minecraft/shaders/core/gui.fsh"),
            StandardCharsets.UTF_8
        );
        assertTrue(shader1216.startsWith("#version 150\n"));
        assertTrue(shader1216.contains("float LineWidth;"));

        for (final String path : BLUR_PATHS) {
            assertTrue(files.containsKey(path), "Missing blur path: " + path);
        }
        final String blurJson = new String(files.get("assets/minecraft/post_effect/blur.json"), StandardCharsets.UTF_8);
        assertTrue(blurJson.contains("\"passes\": []"));

        for (final String path : WARNING_PATHS) {
            assertTrue(files.containsKey(path), "Missing warning path: " + path);
        }
        assertArrayEquals(
            files.get("assets/minecraft/textures/gui/sprites/dialog/warning_button.png"),
            files.get("assets/minecraft/textures/gui/sprites/dialog/warning_button_disabled.png")
        );
    }

    @Test
    void togglesDisableFocusOutlineBlurAndWarningIndependently() {
        final PackOptions disabledAll = PackOptions.DEFAULT
            .withHideFocusOutline(false)
            .withHideDialogBlur(false)
            .withHideDialogWarning(false);

        final Map<String, byte[]> files = PackWriter.write(disabledAll, List.of());
        final String meta = new String(files.get("pack.mcmeta"), StandardCharsets.UTF_8);

        assertFalse(meta.contains("\"overlays\""));
        assertFalse(files.containsKey("canvas_focus_63/assets/minecraft/shaders/core/gui.fsh"));
        assertFalse(files.containsKey("canvas_focus_97/assets/minecraft/shaders/core/gui.fsh"));
        for (final String path : BLUR_PATHS) {
            assertFalse(files.containsKey(path), "Blur path should be omitted: " + path);
        }
        for (final String path : WARNING_PATHS) {
            assertFalse(files.containsKey(path), "Warning path should be omitted: " + path);
        }

        final Map<String, byte[]> blurOnly = PackWriter.write(
            PackOptions.DEFAULT.withHideFocusOutline(false).withHideDialogWarning(false),
            List.of()
        );
        for (final String path : BLUR_PATHS) {
            assertTrue(blurOnly.containsKey(path));
        }
        for (final String path : WARNING_PATHS) {
            assertFalse(blurOnly.containsKey(path));
        }
        assertFalse(blurOnly.containsKey("canvas_focus_63/assets/minecraft/shaders/core/gui.fsh"));
    }
}
