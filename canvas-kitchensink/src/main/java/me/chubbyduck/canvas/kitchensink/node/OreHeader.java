package me.chubbyduck.canvas.kitchensink.node;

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
 * Optional OreUI window header strip with centered title, optional left back icon, and optional right close icon.
 */
@NullMarked
public class OreHeader extends Node {

    private static final int HEIGHT = 20;
    private static final int ICON_HIT_WIDTH = 20;
    private static final int ICON_PADDING = 7;

    @SuppressWarnings("NullAway.Init")
    private static NineSlice headerSkin;
    @SuppressWarnings("NullAway.Init")
    private static Sprite backSprite;
    @SuppressWarnings("NullAway.Init")
    private static Sprite closeSprite;

    private final Component title;
    private final @Nullable Runnable onBack;
    private final @Nullable Runnable onClose;

    private OreHeader() {
        this(Component.empty(), null, null);
    }

    public OreHeader(
        final Component title,
        final @Nullable Runnable onBack,
        final @Nullable Runnable onClose
    ) {
        this.title = title;
        this.onBack = onBack;
        this.onClose = onClose;
    }

    public static OreHeader of(
        final Component title,
        final @Nullable Runnable onBack,
        final @Nullable Runnable onClose
    ) {
        return new OreHeader(title, onBack, onClose);
    }

    @Override
    protected void register(final AssetRegistrar assets) {
        headerSkin = assets.registerNineSlice(Key.key("kitchensink", "ore_header/bar"), OreSkins.panelHeader());
        backSprite = assets.registerSprite(Key.key("kitchensink", "ore_header/back"), theme ->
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
        closeSprite = assets.registerSprite(Key.key("kitchensink", "ore_header/close"), theme ->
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
        context.nineSlice(headerSkin, rect);

        final int textY = rect.y() + 1 + (rect.height() - 3 - 8) / 2;
        final int titleWidth = context.textWidth(this.title);
        final int titleX = rect.x() + Math.max(0, (rect.width() - titleWidth) / 2);
        context.text(this.title, titleX, textY, context.theme().palette().text());

        if (this.onBack != null) {
            final Size size = context.spriteSize(backSprite);
            final int iconY = rect.y() + 1 + (rect.height() - 3 - size.height()) / 2;
            context.sprite(backSprite, rect.x() + ICON_PADDING, iconY);
            context.hit(new Rect(rect.x(), rect.y(), ICON_HIT_WIDTH, rect.height()), this.onBack);
        }
        if (this.onClose != null) {
            final Size size = context.spriteSize(closeSprite);
            final int iconY = rect.y() + 1 + (rect.height() - 3 - size.height()) / 2;
            context.sprite(closeSprite, rect.right() - ICON_PADDING - size.width(), iconY);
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
}
