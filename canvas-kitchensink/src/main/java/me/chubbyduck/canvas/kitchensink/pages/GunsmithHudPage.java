package me.chubbyduck.canvas.kitchensink.pages;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import me.chubbyduck.canvas.elements.control.SlotTile;
import me.chubbyduck.canvas.elements.display.Spacer;
import me.chubbyduck.canvas.elements.layout.Column;
import me.chubbyduck.canvas.elements.layout.Flex;
import me.chubbyduck.canvas.elements.layout.Row;
import me.chubbyduck.canvas.kitchensink.node.GunsmithHudIcons;
import me.chubbyduck.canvas.kitchensink.node.GunsmithIcons;
import me.chubbyduck.canvas.kitchensink.pages.GunsmithCatalog.Attachment;
import me.chubbyduck.canvas.kitchensink.pages.GunsmithCatalog.Stats;
import me.chubbyduck.canvas.kitchensink.pages.GunsmithCatalog.Weapon;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.layout.Justify;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.state.Scope;
import me.chubbyduck.canvas.state.State;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Floating-HUD gunsmith demo: retained Ore left stats panel plus a lightweight transparent inverted-L right HUD
 * (horizontal slot strip with contextual per-slot unequip glyph + vertical right-edge backpack column).
 */
@NullMarked
public class GunsmithHudPage implements NodeLike {

    public static final int DEFAULT_GAP = GunsmithCatalog.DEFAULT_GAP;
    private static final int LEFT_WIDTH = GunsmithCatalog.WINDOW_WIDTH;
    private static final int RIGHT_WIDTH = GunsmithCatalog.WINDOW_WIDTH;
    public static final int WIDTH = LEFT_WIDTH + DEFAULT_GAP + RIGHT_WIDTH;

    private static Component slotTooltip(final GunsmithIcons.Slot slot, final @Nullable Attachment equipped) {
        if (equipped == null) {
            return Component.text(slot.display(), NamedTextColor.WHITE);
        }
        return Component.text(slot.display() + "：", NamedTextColor.GRAY)
            .append(Component.text(equipped.name(), NamedTextColor.WHITE));
    }

    @Override
    public Node getNode(final Scope scope) {
        final State<Weapon> weapon = scope.useState(Weapon.M4A1);
        final State<GunsmithIcons.Slot> activeSlot = scope.useState(GunsmithIcons.Slot.OPTIC);
        final State<Map<GunsmithIcons.Slot, Attachment>> loadout = scope.useState(GunsmithCatalog.presetAssault());
        final State<Integer> centerGap = scope.useState(DEFAULT_GAP);

        final Weapon currentWeapon = weapon.get();
        final GunsmithIcons.Slot currentSlot = activeSlot.get();
        final Map<GunsmithIcons.Slot, Attachment> equipped = loadout.get();
        final int gap = centerGap.get();

        final Stats stats = Stats.compute(currentWeapon, equipped);
        final @Nullable Attachment activeAttachment = equipped.get(currentSlot);

        final Node leftWindow = GunsmithCatalog.buildStatsWindow(
            scope, currentWeapon, weapon, equipped, stats, gap, centerGap
        );

        final Flex.Builder slotsRow = Row.builder().gap(2).align(Align.START);
        for (final GunsmithIcons.Slot slot : GunsmithIcons.Slot.values()) {
            final @Nullable Attachment mounted = equipped.get(slot);
            final boolean selected = slot == currentSlot;
            final Node tile = SlotTile.builder()
                .frame(selected ? GunsmithHudIcons.tileSelected() : GunsmithHudIcons.tileNormal())
                .icon(mounted != null ? GunsmithHudIcons.attachmentIcon(mounted.id()) : GunsmithHudIcons.emptySlotIcon(slot))
                .badge(mounted != null ? GunsmithHudIcons.cornerBadge() : null)
                .onClick(() -> activeSlot.set(slot))
                .tooltip(slotTooltip(slot, mounted))
                .plainLabel((selected ? "> " : "") + slot.display() + (mounted != null ? "：" + mounted.name() : "（空）"))
                .build();
            final Node underSlot = selected && mounted != null
                ? SlotTile.builder()
                    .borderless(true)
                    .icon(GunsmithHudIcons.unequipIcon(true))
                    .size(11)
                    .onClick(() -> loadout.update(cur -> GunsmithCatalog.removeSlot(cur, slot)))
                    .tooltip(Component.text("卸下" + slot.display(), NamedTextColor.GRAY))
                    .plainLabel("⊗ 卸下" + slot.display())
                    .build()
                : Spacer.of(SlotTile.DEFAULT_SIZE, 11);

            slotsRow.add(Column.builder()
                .gap(3)
                .align(Align.CENTER)
                .add(tile)
                .add(underSlot)
                .build());
        }

        final List<Attachment> backpackItems = new ArrayList<>();
        for (final Attachment option : GunsmithCatalog.optionsFor(currentSlot)) {
            if (activeAttachment == null || !activeAttachment.id().equals(option.id())) {
                backpackItems.add(option);
            }
        }

        final Flex.Builder backpackColumn = Column.builder().gap(3).align(Align.END);
        for (final Attachment option : backpackItems) {
            backpackColumn.add(SlotTile.builder()
                .frame(GunsmithHudIcons.tileBackpack())
                .icon(GunsmithHudIcons.attachmentIcon(option.id()))
                .onClick(() -> loadout.update(cur -> GunsmithCatalog.equipAttachment(cur, currentSlot, option)))
                .tooltip(option.tooltip(false))
                .plainLabel("+ " + option.name())
                .build());
        }

        final Node rightHud = Column.builder()
            .width(RIGHT_WIDTH)
            .gap(5)
            .align(Align.END)
            .add(slotsRow.build())
            .add(backpackColumn.build())
            .add(Spacer.flexible())
            .build();

        return Row.builder()
            .justify(Justify.CENTER)
            .align(Align.STRETCH)
            .add(Row.builder()
                .width(LEFT_WIDTH + gap + RIGHT_WIDTH)
                .align(Align.STRETCH)
                .add(leftWindow)
                .add(Spacer.flexible())
                .add(rightHud)
                .build())
            .build();
    }
}
