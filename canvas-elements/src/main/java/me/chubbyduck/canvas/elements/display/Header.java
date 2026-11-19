package me.chubbyduck.canvas.elements.display;

import me.chubbyduck.canvas.asset.AssetRegistrar;
import me.chubbyduck.canvas.asset.NineSlice;
import me.chubbyduck.canvas.asset.Sprite;
import me.chubbyduck.canvas.elements.skin.OreSkins;
import me.chubbyduck.canvas.elements.skin.PixelCanvas;
import me.chubbyduck.canvas.layout.LayoutContext;
import me.chubbyduck.canvas.layout.Rect;
import me.chubbyduck.canvas.layout.Size;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.paint.PaintContext;
import me.chubbyduck.canvas.paint.PlainContext;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Window header strip with centered title, optional left back button, optional right close button, and overridable skins.
 */
@NullMarked
public class Header extends Node {

    private static final int HEIGHT = 20;
    private static final int ICON_HIT_WIDTH = 20;
    private static final int ICON_PADDING = 7;

    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultSkin;
    @SuppressWarnings("NullAway.Init")
    private static Sprite defaultBack;
    @SuppressWarnings("NullAway.Init")
    private static Sprite defaultClose;

    private final Component title;
    private final @Nullable Runnable onBack;
    private final @Nullable Runnable onClose;
    private final @Nullable NineSlice skin;
    private final @Nullable Sprite backIcon;
    private final @Nullable Sprite closeIcon;

    private Header() {
        this.title = Component.empty();
        this.onBack = null;
        this.onClose = null;
        this.skin = null;
        this.backIcon = null;
        this.closeIcon = null;
    }

    private Header(final Builder builder) {
        this.title = builder.title;
        this.onBack = builder.onBack;
        this.onClose = builder.onClose;
        this.skin = builder.skin;
        this.backIcon = builder.backIcon;
        this.closeIcon = builder.closeIcon;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    protected void register(final AssetRegistrar assets) {
        defaultSkin = assets.registerNineSlice(Key.key("canvas", "header/skin"), OreSkins.panelHeader());
        defaultBack = assets.registerSprite(Key.key("canvas", "header/back"), theme ->
            PixelCanvas.canvas(4, 7).shape(0, 0, theme.palette().text(),
                "...#",
                "..#.",
                ".#..",
                "#...",
                ".#..",
                "..#.",
                "...#"
            ).image()
        );
        defaultClose = assets.registerSprite(Key.key("canvas", "header/close"), theme ->
            PixelCanvas.canvas(7, 7).shape(0, 0, theme.palette().text(),
                "#.....#",
                ".#...#.",
                "..#.#..",
                "...#...",
                "..#.#..",
                ".#...#.",
                "#.....#"
            ).image()
        );
    }

    @Override
    protected Size measure(final LayoutContext context) {
        final int titleWidth = context.textWidth(this.title);
        final int sideReserve = (this.onBack != null || this.onClose != null) ? 2 * ICON_HIT_WIDTH : 12;
        return new Size(titleWidth + sideReserve, HEIGHT);
    }

    @Override
    protected void paint(final PaintContext context) {
        final Rect rect = context.rect();
        context.nineSlice(this.skin != null ? this.skin : defaultSkin, rect);

        final int textY = rect.y() + 1 + (rect.height() - 3 - 8) / 2;
        final int titleWidth = context.textWidth(this.title);
        final int titleX = rect.x() + Math.max(0, (rect.width() - titleWidth) / 2);
        context.text(this.title, titleX, textY, context.theme().palette().text());

        if (this.onBack != null) {
            final Sprite back = this.backIcon != null ? this.backIcon : defaultBack;
            final Size size = context.spriteSize(back);
            final int iconY = rect.y() + 1 + (rect.height() - 3 - size.height()) / 2;
            context.sprite(back, rect.x() + ICON_PADDING, iconY);
            context.hit(new Rect(rect.x(), rect.y(), ICON_HIT_WIDTH, rect.height()), this.onBack);
        }
        if (this.onClose != null) {
            final Sprite close = this.closeIcon != null ? this.closeIcon : defaultClose;
            final Size size = context.spriteSize(close);
            final int iconY = rect.y() + 1 + (rect.height() - 3 - size.height()) / 2;
            context.sprite(close, rect.right() - ICON_PADDING - size.width(), iconY);
            context.hit(new Rect(rect.right() - ICON_HIT_WIDTH, rect.y(), ICON_HIT_WIDTH, rect.height()), this.onClose);
        }
    }

    @Override
    protected void plain(final PlainContext context) {
        if (this.onBack != null) {
            context.button(Component.text("< 返回"), this.onBack);
        }
        context.text(Component.text().decorate(TextDecoration.BOLD).append(this.title).build());
        if (this.onClose != null) {
            context.button(Component.text("× 关闭"), this.onClose);
        }
    }

    public static final class Builder {

        private Component title = Component.empty();
        private @Nullable Runnable onBack;
        private @Nullable Runnable onClose;
        private @Nullable NineSlice skin;
        private @Nullable Sprite backIcon;
        private @Nullable Sprite closeIcon;

        private Builder() {
        }

        public Builder title(final Component title) {
            this.title = title;
            return this;
        }

        public Builder title(final String title) {
            return this.title(Component.text(title));
        }

        public Builder onBack(final @Nullable Runnable onBack) {
            this.onBack = onBack;
            return this;
        }

        public Builder onClose(final @Nullable Runnable onClose) {
            this.onClose = onClose;
            return this;
        }

        public Builder skin(final @Nullable NineSlice skin) {
            this.skin = skin;
            return this;
        }

        public Builder backIcon(final @Nullable Sprite backIcon) {
            this.backIcon = backIcon;
            return this;
        }

        public Builder closeIcon(final @Nullable Sprite closeIcon) {
            this.closeIcon = closeIcon;
            return this;
        }

        public Header build() {
            return new Header(this);
        }
    }
}
