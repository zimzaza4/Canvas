package me.chubbyduck.canvas.elements.display;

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
import org.jspecify.annotations.Nullable;

/**
 * Window footer strip with a top divider rule, elevated fill, padded child slot, and overridable background skin.
 */
@NullMarked
public class Footer extends Node {

    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultSkin;

    private final Node content;
    private final @Nullable NineSlice skin;

    private Footer() {
        this.content = Column.builder().build();
        this.skin = null;
    }

    private Footer(final Builder builder) {
        this.content = Column.builder()
            .padding(builder.padding)
            .align(Align.STRETCH)
            .add(builder.content)
            .build();
        this.skin = builder.skin;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Footer of(final NodeLike content) {
        return builder().content(content).build();
    }

    @Override
    public List<? extends NodeLike> children() {
        return List.of(this.content);
    }

    @Override
    protected void register(final AssetRegistrar assets) {
        defaultSkin = assets.registerNineSlice(Key.key("canvas", "footer/skin"), theme -> {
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
        context.nineSlice(this.skin != null ? this.skin : defaultSkin, context.rect());
    }

    public static final class Builder {

        private NodeLike content = Column.builder().build();
        private Insets padding = Insets.of(5, 6, 5, 6);
        private @Nullable NineSlice skin;

        private Builder() {
        }

        public Builder content(final NodeLike content) {
            this.content = content;
            return this;
        }

        public Builder padding(final Insets padding) {
            this.padding = padding;
            return this;
        }

        public Builder skin(final @Nullable NineSlice skin) {
            this.skin = skin;
            return this;
        }

        public Footer build() {
            return new Footer(this);
        }
    }
}
