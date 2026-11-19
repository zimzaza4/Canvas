package me.chubbyduck.canvas.kitchensink.pages;

import java.util.List;
import java.util.Map;
import me.chubbyduck.canvas.elements.control.Button;
import me.chubbyduck.canvas.elements.control.Card;
import me.chubbyduck.canvas.elements.display.Divider;
import me.chubbyduck.canvas.elements.display.Footer;
import me.chubbyduck.canvas.elements.display.Header;
import me.chubbyduck.canvas.elements.display.Spacer;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.layout.Column;
import me.chubbyduck.canvas.elements.layout.Flex;
import me.chubbyduck.canvas.elements.layout.Row;
import me.chubbyduck.canvas.kitchensink.node.GunsmithIcons;
import me.chubbyduck.canvas.kitchensink.node.SlotTab;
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
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Ore UI gunsmith workbench demo: two detached floating windows separated by an adjustable unobstructed center viewport
 * for BetterModel 3D rendering.
 */
@NullMarked
public class GunsmithPage implements NodeLike {

    public static final int DEFAULT_GAP = GunsmithCatalog.DEFAULT_GAP;
    private static final int WINDOW_WIDTH = GunsmithCatalog.WINDOW_WIDTH;
    public static final int WIDTH = WINDOW_WIDTH * 2 + DEFAULT_GAP;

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
        final List<Attachment> options = GunsmithCatalog.optionsFor(currentSlot);
        final @Nullable Attachment activeAttachment = equipped.get(currentSlot);

        final Node leftWindow = GunsmithCatalog.buildStatsWindow(
            scope, currentWeapon, weapon, equipped, stats, gap, centerGap
        );

        final Flex.Builder slotRow = Row.builder().gap(7);
        for (final GunsmithIcons.Slot slot : GunsmithIcons.Slot.values()) {
            final @Nullable Attachment slotItem = equipped.get(slot);
            final Component tip = slotItem == null
                ? Component.text(slot.display() + "（未装配）", NamedTextColor.GRAY)
                : Component.text(slot.display() + "：").append(Component.text(slotItem.name(), NamedTextColor.GREEN));
            slotRow.add(new SlotTab(
                slot,
                slot == currentSlot,
                slotItem != null,
                () -> activeSlot.set(slot),
                tip
            ));
        }

        final Flex.Builder cardList = Column.builder().gap(3).align(Align.STRETCH);
        for (final Attachment option : options) {
            final boolean isEquipped = activeAttachment != null && activeAttachment.id().equals(option.id());
            final Component trailing = isEquipped
                ? Component.text("已装", TextColor.color(0x1D6E17)).decoration(TextDecoration.BOLD, true)
                : Component.text("$" + option.cost(), TextColor.color(0x555659));
            cardList.add(Card.builder()
                .title(option.name())
                .trailing(trailing)
                .subtitle(option.compactSummary())
                .active(isEquipped)
                .onClick(() -> loadout.update(cur -> GunsmithCatalog.toggleAttachment(cur, currentSlot, option)))
                .tooltip(option.tooltip(isEquipped))
                .plainLabel(Component.text((isEquipped ? "[已装] " : "") + option.name() + " ($" + option.cost() + ") ").append(option.compactSummary()))
                .build());
        }

        final Node rightBody = Column.builder()
            .gap(4)
            .align(Align.STRETCH)
            .add(slotRow.build())
            .add(Row.builder()
                .justify(Justify.SPACE_BETWEEN)
                .align(Align.CENTER)
                .add(Text.title(currentSlot.display()))
                .add(activeAttachment != null
                    ? Text.of(Component.text("已装配", TextColor.color(0x35B832)))
                    : Text.muted("未装配"))
                .build())
            .add(Divider.create())
            .add(cardList.build())
            .add(Spacer.flexible())
            .add(Row.builder()
                .gap(4)
                .add(Button.builder()
                    .label("卸下")
                    .disabled(activeAttachment == null)
                    .tooltip("卸下当前槽位配件")
                    .onClick(() -> loadout.update(cur -> GunsmithCatalog.removeSlot(cur, currentSlot)))
                    .build()
                    .grow(1))
                .add(Button.builder()
                    .label("清空")
                    .disabled(equipped.isEmpty())
                    .tooltip("清空所有已装配配件")
                    .onClick(() -> loadout.set(Map.of()))
                    .build()
                    .grow(1))
                .build())
            .build()
            .grow(1);

        final Map<GunsmithIcons.Slot, Attachment> assault = GunsmithCatalog.presetAssault();
        final Map<GunsmithIcons.Slot, Attachment> stealth = GunsmithCatalog.presetStealth();
        final Node presetFooter = Row.builder()
            .gap(3)
            .align(Align.CENTER)
            .add(Button.builder()
                .label("原厂")
                .selected(equipped.isEmpty())
                .tooltip("恢复素枪默认配置")
                .onClick(() -> loadout.set(Map.of()))
                .build()
                .grow(1))
            .add(Button.builder()
                .label("突击")
                .selected(equipped.equals(assault))
                .tooltip("应用突击平衡配装方案")
                .onClick(() -> loadout.set(assault))
                .build()
                .grow(1))
            .add(Button.builder()
                .label("潜行")
                .selected(equipped.equals(stealth))
                .tooltip("应用消音精确配装方案")
                .onClick(() -> loadout.set(stealth))
                .build()
                .grow(1))
            .build();

        final Node rightWindow = GunsmithCatalog.floatingWindow(
            WINDOW_WIDTH,
            Header.builder().title("配件装卸").onClose(() -> scope.session().close()).build(),
            rightBody,
            Footer.of(presetFooter)
        );

        return Row.builder()
            .justify(Justify.CENTER)
            .align(Align.STRETCH)
            .add(Row.builder()
                .width(WINDOW_WIDTH * 2 + gap)
                .align(Align.STRETCH)
                .add(leftWindow)
                .add(Spacer.flexible())
                .add(rightWindow)
                .build())
            .build();
    }
}
