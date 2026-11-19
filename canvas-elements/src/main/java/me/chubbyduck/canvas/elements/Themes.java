package me.chubbyduck.canvas.elements;

import java.util.List;
import me.chubbyduck.canvas.asset.Theme;
import org.jspecify.annotations.NullMarked;

/**
 * The built-in OreUI themes.
 */
@NullMarked
public final class Themes {

    /**
     * Light grey cards and buttons, dark text, green selection.
     */
    public static final Theme ORE = new Theme(
        "ore",
        new Theme.Palette(
            0xFFCECFD1,
            0xFFCECFD1,
            0xFF6F7073,
            0xFFE0E0E2,
            0xFF1E1E1F,
            0xFF000000,
            0xFFE0E0E2,
            0xFFEBEBEC,
            0xFFAFB0B3,
            0xFF8A8B8E,
            0xFF575759,
            0xFF3B8327,
            0xFF629B51,
            0xFF4F8F3C,
            0xFF1D4C13,
            0xFF1E1E1F,
            0xFF67746B,
            0xFFFCFCFC,
            0xFFB1B2B5,
            0xFF7E7E80
        ),
        new Theme.Metrics(1, 1, 20, 20, 6)
    );

    /**
     * Authentic Bedrock Dark Ore UI: matte charcoal surfaces, stone controls, emerald green accent.
     */
    public static final Theme ORE_DARK = new Theme(
        "ore_dark",
        new Theme.Palette(
            0xFF313233,
            0xFFD0D1D4,
            0xFF232425,
            0xFF48494A,
            0xFF1E1E1F,
            0xFF1E1E1F,
            0xFFE8E9EB,
            0xFF414244,
            0xFF272829,
            0xFF1E1E1F,
            0xFFB1B2B5,
            0xFF3C8527,
            0xFF52A535,
            0xFF337321,
            0xFF2A641C,
            0xFFFFFFFF,
            0xFFD0D1D4,
            0xFFFFFFFF,
            0xFF48494A,
            0xFF8C8D90
        ),
        new Theme.Metrics(1, 1, 20, 20, 6)
    );

    private Themes() {
    }

    public static List<Theme> all() {
        return List.of(ORE, ORE_DARK);
    }
}
