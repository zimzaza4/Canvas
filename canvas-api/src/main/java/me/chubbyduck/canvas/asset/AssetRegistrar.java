package me.chubbyduck.canvas.asset;

import java.awt.image.BufferedImage;
import me.chubbyduck.canvas.node.Node;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

/**
 * Passed to {@link Node#register}.
 */
@NullMarked
public interface AssetRegistrar {

    /**
     * A single image, painted per theme.
     */
    Sprite registerSprite(Key key, Painter painter);

    /**
     * A single image painted per theme with an oversample factor (for example {@code 4} for 4x HiDPI sprites).
     */
    default Sprite registerSprite(final Key key, final Painter painter, final int oversample) {
        return this.registerSprite(key, painter);
    }

    /**
     * A fixed image that is the same in every theme.
     */
    default Sprite registerImage(Key key, BufferedImage image) {
        return this.registerSprite(key, _ -> image);
    }

    /**
     * A fixed image with an oversample factor that is the same in every theme.
     */
    default Sprite registerImage(final Key key, final BufferedImage image, final int oversample) {
        return this.registerSprite(key, _ -> image, oversample);
    }

    /**
     * A nine-slice skin that can be drawn at any size.
     */
    NineSlice registerNineSlice(Key key, NineSlicePainter painter);

}
