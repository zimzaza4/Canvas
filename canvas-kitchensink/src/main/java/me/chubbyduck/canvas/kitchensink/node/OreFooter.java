package me.chubbyduck.canvas.kitchensink.node;

import java.util.List;
import me.chubbyduck.canvas.asset.AssetRegistrar;
import me.chubbyduck.canvas.asset.NineSlice;
import me.chubbyduck.canvas.asset.NineSliceImage;
import me.chubbyduck.canvas.elements.layout.Column;
import me.chubbyduck.canvas.elements.skin.OreSkins;
import me.chubbyduck.canvas.elements.skin.PixelCanvas;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.layout.Insets;
import me.chubbyduck.canvas.layout.LayoutContext;
import me.chubbyduck.canvas.layout.Rect;
import me.chubbyduck.canvas.layout.Size;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.paint.PaintContext;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

/**
 * Optional OreUI window footer strip: a top rule, elevated footer fill, and padded child slot.
 */
@NullMarked
public class OreFooter extends Node {

    @SuppressWarnings("NullAway.Init")
    private static NineSlice footerSkin;

    private final Node content;

    private OreFooter() {
        this.content = Column.builder().build();
    }

    public OreFooter(final NodeLike content) {
        this.content = Column.builder()
            .padding(Insets.of(5, 6, 5, 6))
            .align(Align.STRETCH)
            .add(content)
            .build();
    }

    @Override
    public List<? extends NodeLike> children() {
        return List.of(this.content);
    }

    @Override
    protected void register(final AssetRegistrar assets) {
        footerSkin = assets.registerNineSlice(Key.key("kitchensink", "ore_footer/bar"), theme -> {
            final var palette = theme.palette();
            final PixelCanvas pixels = PixelCanvas.canvas(5, 5)
                .fill(palette.header())
                .fill(0, 0, 5, 1, palette.rule())
                .fill(1, 1, 3, 1, OreSkins.lighten(palette.header(), 0.08f))
                .fill(0, 0, 1, 5, palette.outline())
                .fill(4, 0, 1, 5, palette.outline())
                .fill(0, 4, 5, 1, palette.outline());
            return new NineSliceImage(pixels.image(), Insets.of(2, 2, 2, 2));
        });
    }

    @Override
    protected Size measure(final LayoutContext context) {
        return context.children().getFirst().measure();
    }

    @Override
    protected void arrange(final Rect rect, final LayoutContext context) {
        context.children().getFirst().place(rect);
    }

    @Override
    protected void paint(final PaintContext context) {
        context.nineSlice(footerSkin, context.rect());
    }
}
