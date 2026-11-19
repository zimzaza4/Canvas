package me.chubbyduck.canvas.kitchensink.node;

import me.chubbyduck.canvas.asset.Sprite;
import me.chubbyduck.canvas.elements.skin.OreSkins;
import me.chubbyduck.canvas.layout.LayoutContext;
import me.chubbyduck.canvas.layout.Rect;
import me.chubbyduck.canvas.layout.Size;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.paint.PaintContext;
import me.chubbyduck.canvas.paint.PlainContext;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Square Ore UI slot selector button with a pixel-art attachment icon and equipped indicator pip.
 */
@NullMarked
public class SlotTab extends Node {

    public static final int SIZE = 20;

    private final GunsmithIcons.Slot slot;
    private final boolean selected;
    private final boolean equipped;
    private final Runnable onClick;
    private final @Nullable Component tooltip;

    public SlotTab(
        final GunsmithIcons.Slot slot,
        final boolean selected,
        final boolean equipped,
        final Runnable onClick,
        final @Nullable Component tooltip
    ) {
        this.slot = slot;
        this.selected = selected;
        this.equipped = equipped;
        this.onClick = onClick;
        this.tooltip = tooltip;
    }

    @Override
    protected Size measure(final LayoutContext context) {
        return new Size(SIZE, SIZE);
    }

    @Override
    protected void paint(final PaintContext context) {
        final Rect rect = context.rect();
        context.nineSlice(this.selected ? GunsmithIcons.cardSelected() : GunsmithIcons.cardNormal(), rect);

        final Sprite icon = GunsmithIcons.slotIcon(this.slot, this.selected);
        final Size iconSize = context.spriteSize(icon);
        final int iconX = rect.x() + (rect.width() - iconSize.width()) / 2;
        final int iconY = rect.y() + OreSkins.buttonContentY(rect.height(), iconSize.height());
        context.sprite(icon, iconX, iconY);

        if (this.equipped) {
            context.sprite(GunsmithIcons.equippedPip(), rect.right() - 5, rect.y() + 2);
        }
        context.hit(rect, this.onClick, this.tooltip);
    }

    @Override
    protected void plain(final PlainContext context) {
        final String label = (this.selected ? "> " : "")
            + this.slot.display()
            + (this.equipped ? " [已装]" : "");
        context.button(Component.text(label), this.tooltip, this.onClick);
    }
}
