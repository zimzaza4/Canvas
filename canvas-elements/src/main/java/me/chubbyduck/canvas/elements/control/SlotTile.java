package me.chubbyduck.canvas.elements.control;

import java.util.Objects;
import me.chubbyduck.canvas.asset.AssetRegistrar;
import me.chubbyduck.canvas.asset.NineSlice;
import me.chubbyduck.canvas.asset.Sprite;
import me.chubbyduck.canvas.elements.skin.OreSkins;
import me.chubbyduck.canvas.elements.skin.Variant;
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
 * Clickable square/rectangular slot tile with optional nine-slice frame, centered sprite, and optional corner badge.
 */
@NullMarked
public class SlotTile extends Node {

    public static final int DEFAULT_SIZE = 22;

    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultNormal;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultSelected;

    private final @Nullable NineSlice frame;
    private final boolean borderless;
    private final boolean selected;
    private final @Nullable Sprite icon;
    private final @Nullable Sprite badge;
    private final int tileWidth;
    private final int tileHeight;
    private final @Nullable Runnable onClick;
    private final @Nullable Component tooltip;
    private final String plainLabel;

    private SlotTile() {
        this.frame = null;
        this.borderless = false;
        this.selected = false;
        this.icon = null;
        this.badge = null;
        this.tileWidth = DEFAULT_SIZE;
        this.tileHeight = DEFAULT_SIZE;
        this.onClick = null;
        this.tooltip = null;
        this.plainLabel = "";
    }

    private SlotTile(final Builder builder) {
        this.frame = builder.frame;
        this.borderless = builder.borderless;
        this.selected = builder.selected;
        this.icon = Objects.requireNonNull(builder.icon, "SlotTile requires an icon");
        this.badge = builder.badge;
        this.tileWidth = builder.width;
        this.tileHeight = builder.height;
        this.onClick = builder.onClick;
        this.tooltip = builder.tooltip;
        this.plainLabel = builder.plainLabel;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    protected void register(final AssetRegistrar assets) {
        defaultNormal = assets.registerNineSlice(Key.key("canvas", "slot_tile/normal"), OreSkins.button(Variant.NORMAL));
        defaultSelected = assets.registerNineSlice(Key.key("canvas", "slot_tile/selected"), OreSkins.button(Variant.SELECTED));
    }

    @Override
    protected Size measure(final LayoutContext context) {
        return new Size(this.tileWidth, this.tileHeight);
    }

    @Override
    protected void paint(final PaintContext context) {
        final Rect rect = context.rect();
        if (!this.borderless) {
            final NineSlice resolvedFrame = this.frame != null
                ? this.frame
                : (this.selected ? defaultSelected : defaultNormal);
            context.nineSlice(resolvedFrame, rect);
        }
        if (this.icon != null) {
            final Size iconSize = context.spriteSize(this.icon);
            final int iconX = rect.x() + (rect.width() - iconSize.width()) / 2;
            final int iconY = rect.y() + (rect.height() - iconSize.height()) / 2;
            context.sprite(this.icon, iconX, iconY);
        }
        if (this.badge != null) {
            final Size badgeSize = context.spriteSize(this.badge);
            context.sprite(this.badge, rect.right() - badgeSize.width() - 1, rect.bottom() - badgeSize.height() - 1);
        }
        if (this.onClick != null) {
            context.hit(rect, this.onClick, this.tooltip);
        }
    }

    @Override
    protected void plain(final PlainContext context) {
        if (this.onClick != null) {
            context.button(Component.text(this.plainLabel), this.tooltip, this.onClick);
        } else {
            context.text(Component.text(this.plainLabel));
        }
    }

    public static final class Builder {

        private @Nullable NineSlice frame;
        private boolean borderless;
        private boolean selected;
        private @Nullable Sprite icon;
        private @Nullable Sprite badge;
        private int width = DEFAULT_SIZE;
        private int height = DEFAULT_SIZE;
        private @Nullable Runnable onClick;
        private @Nullable Component tooltip;
        private String plainLabel = "";

        private Builder() {
        }

        public Builder frame(final @Nullable NineSlice frame) {
            this.frame = frame;
            return this;
        }

        public Builder borderless(final boolean borderless) {
            this.borderless = borderless;
            return this;
        }

        public Builder selected(final boolean selected) {
            this.selected = selected;
            return this;
        }

        public Builder icon(final Sprite icon) {
            this.icon = icon;
            return this;
        }

        public Builder badge(final @Nullable Sprite badge) {
            this.badge = badge;
            return this;
        }

        public Builder size(final int square) {
            return this.size(square, square);
        }

        public Builder size(final int width, final int height) {
            this.width = width;
            this.height = height;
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

        public Builder tooltip(final @Nullable String tooltip) {
            this.tooltip = tooltip == null ? null : Component.text(tooltip);
            return this;
        }

        public Builder plainLabel(final String plainLabel) {
            this.plainLabel = plainLabel;
            return this;
        }

        public SlotTile build() {
            return new SlotTile(this);
        }
    }
}
