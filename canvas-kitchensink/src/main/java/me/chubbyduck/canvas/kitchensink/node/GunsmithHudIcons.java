package me.chubbyduck.canvas.kitchensink.node;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.imageio.ImageIO;
import me.chubbyduck.canvas.asset.AssetRegistrar;
import me.chubbyduck.canvas.asset.NineSlice;
import me.chubbyduck.canvas.asset.NineSliceImage;
import me.chubbyduck.canvas.asset.Sprite;
import me.chubbyduck.canvas.layout.Insets;
import me.chubbyduck.canvas.node.Node;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

/**
 * PNG-backed slot frames, empty-slot line icons, per-attachment sprites, and inline unequip glyph.
 */
@NullMarked
public class GunsmithHudIcons extends Node {

    private static final String TEXTURE_DIR = "/textures/gunsmith_hud/";
    private static final Map<GunsmithIcons.Slot, Sprite> EMPTY_SLOTS = new EnumMap<>(GunsmithIcons.Slot.class);
    private static final Map<String, Sprite> ATTACHMENTS = new HashMap<>();
    private static final List<String> ATTACHMENT_IDS = List.of(
        "exps3", "t2", "acog", "razor",
        "socom", "brake", "flash", "comp",
        "rk2", "angled", "stubby", "laser"
    );

    @SuppressWarnings("NullAway.Init")
    private static NineSlice tileNormal;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice tileSelected;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice tileBackpack;
    @SuppressWarnings("NullAway.Init")
    private static Sprite cornerBadge;
    @SuppressWarnings("NullAway.Init")
    private static Sprite closeIcon;
    @SuppressWarnings("NullAway.Init")
    private static Sprite unequipEnabled;
    @SuppressWarnings("NullAway.Init")
    private static Sprite unequipDisabled;

    private GunsmithHudIcons() {
    }

    public static NineSlice tileNormal() {
        return tileNormal;
    }

    public static NineSlice tileSelected() {
        return tileSelected;
    }

    public static NineSlice tileBackpack() {
        return tileBackpack;
    }

    public static Sprite cornerBadge() {
        return cornerBadge;
    }

    public static Sprite closeIcon() {
        return closeIcon;
    }

    public static Sprite unequipIcon(final boolean enabled) {
        return enabled ? unequipEnabled : unequipDisabled;
    }

    public static Sprite emptySlotIcon(final GunsmithIcons.Slot slot) {
        return Objects.requireNonNull(EMPTY_SLOTS.get(slot), "GunsmithHudIcons.class is not registered at bootstrap");
    }

    public static Sprite attachmentIcon(final String id) {
        return Objects.requireNonNull(ATTACHMENTS.get(id), "Unknown gunsmith HUD attachment icon: " + id);
    }

    private static BufferedImage loadPng(final String name) {
        final String path = TEXTURE_DIR + name + ".png";
        try (final InputStream stream = GunsmithHudIcons.class.getResourceAsStream(path)) {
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

    private static NineSlice registerFixedNine(
        final AssetRegistrar assets,
        final String name,
        final Insets border
    ) {
        final BufferedImage image = loadPng(name);
        return assets.registerNineSlice(
            Key.key("kitchensink", "gunsmith_hud/" + name),
            _ -> new NineSliceImage(image, border)
        );
    }

    private static Sprite registerFixedSprite(final AssetRegistrar assets, final String name) {
        final BufferedImage image = loadPng(name);
        final int oversample = image.getWidth() >= 36 ? 4 : 1;
        return assets.registerImage(Key.key("kitchensink", "gunsmith_hud/" + name), image, oversample);
    }

    @Override
    protected void register(final AssetRegistrar assets) {
        tileNormal = registerFixedNine(assets, "tile_normal", Insets.of(2, 2, 2, 2));
        tileSelected = registerFixedNine(assets, "tile_selected", Insets.of(3, 3, 3, 3));
        tileBackpack = registerFixedNine(assets, "tile_backpack", Insets.of(2, 2, 2, 2));

        cornerBadge = registerFixedSprite(assets, "corner_badge");
        closeIcon = registerFixedSprite(assets, "close");
        unequipEnabled = registerFixedSprite(assets, "unequip_enabled");
        unequipDisabled = registerFixedSprite(assets, "unequip_disabled");

        for (final GunsmithIcons.Slot slot : GunsmithIcons.Slot.values()) {
            EMPTY_SLOTS.put(slot, registerFixedSprite(assets, "empty_" + slot.name().toLowerCase(Locale.ROOT)));
        }
        for (final String id : ATTACHMENT_IDS) {
            ATTACHMENTS.put(id, registerFixedSprite(assets, "att_" + id));
        }
    }
}
