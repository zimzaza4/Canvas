package me.chubbyduck.canvas.elements.control;

import me.chubbyduck.canvas.asset.AssetRegistrar;
import me.chubbyduck.canvas.asset.NineSlice;
import me.chubbyduck.canvas.asset.NineSliceImage;
import me.chubbyduck.canvas.elements.skin.OreSkins;
import me.chubbyduck.canvas.elements.skin.PixelCanvas;
import me.chubbyduck.canvas.elements.skin.Variant;
import me.chubbyduck.canvas.layout.Insets;
import me.chubbyduck.canvas.layout.LayoutContext;
import me.chubbyduck.canvas.layout.Rect;
import me.chubbyduck.canvas.layout.Size;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.paint.PaintContext;
import me.chubbyduck.canvas.paint.PlainContext;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Clickable two-line list card with title, optional trailing status, optional subtitle, active state, and custom skins.
 */
@NullMarked
public class Card extends Node {

    private static final int HEIGHT = 26;

    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultNormal;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultActive;

    private final String title;
    private final @Nullable Component trailing;
    private final @Nullable Component subtitle;
    private final boolean active;
    private final @Nullable Runnable onClick;
    private final @Nullable Component tooltip;
    private final @Nullable Component plainLabel;
    private final @Nullable NineSlice normalSkin;
    private final @Nullable NineSlice activeSkin;

    private Card() {
        this.title = "";
        this.trailing = null;
        this.subtitle = null;
        this.active = false;
        this.onClick = null;
        this.tooltip = null;
        this.plainLabel = null;
        this.normalSkin = null;
        this.activeSkin = null;
    }

    private Card(final Builder builder) {
        this.title = builder.title;
        this.trailing = builder.trailing;
        this.subtitle = builder.subtitle;
        this.active = builder.active;
        this.onClick = builder.onClick;
        this.tooltip = builder.tooltip;
        this.plainLabel = builder.plainLabel;
        this.normalSkin = builder.normalSkin;
        this.activeSkin = builder.activeSkin;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    protected void register(final AssetRegistrar assets) {
        defaultNormal = assets.registerNineSlice(Key.key("canvas", "card/normal"), OreSkins.button(Variant.NORMAL));
        defaultActive = assets.registerNineSlice(Key.key("canvas", "card/active"), theme -> {
            final var palette = theme.palette();
            final int corner = OreSkins.isLight(palette.surface()) ? palette.highlightStrong() : palette.highlight();
            final PixelCanvas pixels = PixelCanvas.canvas(7, 7)
                .fill(palette.surfaceRaised())
                .outline(1, 1, 5, 3, palette.highlight())
                .set(5, 1, corner)
                .set(1, 3, corner)
                .fill(1, 4, 5, 2, palette.shade())
                .fill(1, 1, 2, 1, palette.accentHighlight())
                .fill(1, 2, 2, 1, palette.accent())
                .fill(1, 3, 2, 1, palette.accentEdge())
                .fill(1, 4, 2, 2, palette.accentShade())
                .fill(3, 1, 1, 5, OreSkins.darken(palette.surfaceRaised(), 0.16f))
                .outline(palette.outlineStrong());
            return new NineSliceImage(pixels.image(), Insets.of(2, 2, 4, 4));
        });
    }

    @Override
    protected Size measure(final LayoutContext context) {
        return new Size(84, HEIGHT);
    }

    @Override
    protected void paint(final PaintContext context) {
        final Rect rect = context.rect();
        final NineSlice skin = this.active
            ? (this.activeSkin != null ? this.activeSkin : defaultActive)
            : (this.normalSkin != null ? this.normalSkin : defaultNormal);
        context.nineSlice(skin, rect);

        final int faceText = OreSkins.controlText(context.theme().palette());
        final int leftX = rect.x() + (this.active ? 6 : 5);
        final int rightX = rect.right() - 5;

        context.text(this.title, leftX, rect.y() + 3, faceText, false);

        if (this.trailing != null) {
            final int statusWidth = context.textWidth(this.trailing);
            context.text(this.trailing, Math.max(leftX, rightX - statusWidth), rect.y() + 3);
        }
        if (this.subtitle != null) {
            context.text(this.subtitle, leftX, rect.y() + 13);
        }
        if (this.onClick != null) {
            context.hit(rect, this.onClick, this.tooltip);
        }
    }

    @Override
    protected void plain(final PlainContext context) {
        final Component label = this.plainLabel != null
            ? this.plainLabel
            : Component.text(this.title);
        if (this.onClick != null) {
            context.button(label, this.tooltip, this.onClick);
        } else {
            context.text(label);
        }
    }

    public static final class Builder {

        private String title = "";
        private @Nullable Component trailing;
        private @Nullable Component subtitle;
        private boolean active;
        private @Nullable Runnable onClick;
        private @Nullable Component tooltip;
        private @Nullable Component plainLabel;
        private @Nullable NineSlice normalSkin;
        private @Nullable NineSlice activeSkin;

        private Builder() {
        }

        public Builder title(final String title) {
            this.title = title;
            return this;
        }

        public Builder trailing(final @Nullable Component trailing) {
            this.trailing = trailing;
            return this;
        }

        public Builder subtitle(final @Nullable Component subtitle) {
            this.subtitle = subtitle;
            return this;
        }

        public Builder active(final boolean active) {
            this.active = active;
            return this;
        }

        public Builder onClick(final @Nullable Runnable onClick) {
            this.onClick = onClick;
            return this;
        }

        public Builder tooltip(final @Nullable Component tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public Builder plainLabel(final @Nullable Component plainLabel) {
            this.plainLabel = plainLabel;
            return this;
        }

        public Builder normalSkin(final @Nullable NineSlice normalSkin) {
            this.normalSkin = normalSkin;
            return this;
        }

        public Builder activeSkin(final @Nullable NineSlice activeSkin) {
            this.activeSkin = activeSkin;
            return this;
        }

        public Card build() {
            return new Card(this);
        }
    }
}
