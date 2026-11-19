package me.chubbyduck.canvas.kitchensink.node;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.imageio.ImageIO;
import me.chubbyduck.canvas.asset.AssetRegistrar;
import me.chubbyduck.canvas.asset.NineSlice;
import me.chubbyduck.canvas.asset.NineSliceImage;
import me.chubbyduck.canvas.asset.Sprite;
import me.chubbyduck.canvas.elements.skin.OreSkins;
import me.chubbyduck.canvas.elements.skin.PixelCanvas;
import me.chubbyduck.canvas.elements.skin.Variant;
import me.chubbyduck.canvas.layout.Insets;
import me.chubbyduck.canvas.node.Node;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

/**
 * Pixel-art textures and Ore UI skins for the gunsmith demo page.
 */
@NullMarked
public class GunsmithIcons extends Node {

    private static final String TEXTURE_DIR = "/textures/gunsmith/";
    private static final int ICON_SIZE = 9;
    private static final Map<Slot, Sprite> SLOT_NORMAL = new EnumMap<>(Slot.class);
    private static final Map<Slot, Sprite> SLOT_SELECTED = new EnumMap<>(Slot.class);

    @SuppressWarnings("NullAway.Init")
    private static Sprite equippedPip;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice cardNormal;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice cardSelected;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice cardEquipped;

    private GunsmithIcons() {
    }

    public static Sprite slotIcon(final Slot slot, final boolean selected) {
        final Map<Slot, Sprite> map = selected ? SLOT_SELECTED : SLOT_NORMAL;
        return Objects.requireNonNull(map.get(slot), "GunsmithIcons.class is not registered at bootstrap");
    }

    public static Sprite equippedPip() {
        return equippedPip;
    }

    public static NineSlice cardNormal() {
        return cardNormal;
    }

    public static NineSlice cardSelected() {
        return cardSelected;
    }

    public static NineSlice cardEquipped() {
        return cardEquipped;
    }

    private static BufferedImage loadPng(final String name) {
        final String path = TEXTURE_DIR + name + ".png";
        try (final InputStream stream = GunsmithIcons.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing texture resource: " + path);
            }
            final BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IllegalStateException("Unreadable PNG texture resource: " + path);
            }
            return image;
        } catch (final IOException exception) {
            throw new UncheckedIOException("Failed to read texture resource: " + path, exception);
        }
    }

    private static Sprite registerSlotSprite(final AssetRegistrar assets, final String assetName) {
        final BufferedImage image = loadPng(assetName);
        final int oversample = image.getWidth() >= ICON_SIZE * 2 ? Math.max(1, image.getWidth() / ICON_SIZE) : 1;
        return assets.registerImage(Key.key("kitchensink", "gunsmith/" + assetName), image, oversample);
    }

    @Override
    protected void register(final AssetRegistrar assets) {
        for (final Slot slot : Slot.values()) {
            final String name = slot.name().toLowerCase(Locale.ROOT);
            SLOT_NORMAL.put(slot, registerSlotSprite(assets, "slot_" + name));
            SLOT_SELECTED.put(slot, registerSlotSprite(assets, "slot_" + name + "_selected"));
        }

        equippedPip = assets.registerSprite(
            Key.key("kitchensink", "gunsmith/equipped_pip"),
            theme -> PixelCanvas.canvas(4, 4)
                .fill(theme.palette().outlineStrong())
                .fill(1, 1, 2, 2, theme.palette().accentHighlight())
                .image()
        );

        cardNormal = assets.registerNineSlice(
            Key.key("kitchensink", "gunsmith/card_normal"),
            OreSkins.button(Variant.NORMAL)
        );
        cardSelected = assets.registerNineSlice(
            Key.key("kitchensink", "gunsmith/card_selected"),
            OreSkins.button(Variant.SELECTED)
        );
        cardEquipped = assets.registerNineSlice(
            Key.key("kitchensink", "gunsmith/card_equipped"),
            theme -> {
                final var palette = theme.palette();
                final int corner = OreSkins.isLight(palette.surface()) ? palette.highlightStrong() : palette.highlight();
                final PixelCanvas pixels = PixelCanvas.canvas(7, 7)
                    .fill(palette.surfaceRaised())
                    .outline(1, 1, 5, 3, palette.highlight())
                    .set(5, 1, corner)
                    .set(1, 3, corner)
                    .fill(1, 4, 5, 2, palette.shade())
                    // Left 2px emerald accent stripe denoting equipped state without full green fill.
                    .fill(1, 1, 2, 1, palette.accentHighlight())
                    .fill(1, 2, 2, 1, palette.accent())
                    .fill(1, 3, 2, 1, palette.accentEdge())
                    .fill(1, 4, 2, 2, palette.accentShade())
                    .fill(3, 1, 1, 5, OreSkins.darken(palette.surfaceRaised(), 0.16f))
                    .outline(palette.outlineStrong());
                return new NineSliceImage(pixels.image(), Insets.of(2, 2, 4, 4));
            }
        );
    }

    /**
     * Attachment slots shown in the gunsmith sidebar.
     */
    public enum Slot {
        OPTIC("瞄具"),
        MUZZLE("枪口"),
        UNDERBARREL("下挂"),
        MAGAZINE("弹匣");

        private final String display;

        Slot(final String display) {
            this.display = display;
        }

        public String display() {
            return this.display;
        }
    }
}
