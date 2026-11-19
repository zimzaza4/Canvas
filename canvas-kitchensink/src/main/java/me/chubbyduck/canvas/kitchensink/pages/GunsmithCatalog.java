package me.chubbyduck.canvas.kitchensink.pages;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import me.chubbyduck.canvas.elements.control.Button;
import me.chubbyduck.canvas.elements.display.Divider;
import me.chubbyduck.canvas.elements.display.Footer;
import me.chubbyduck.canvas.elements.display.Header;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.elements.display.ProgressBar;
import me.chubbyduck.canvas.elements.display.Spacer;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.layout.Column;
import me.chubbyduck.canvas.elements.layout.Flex;
import me.chubbyduck.canvas.elements.layout.Row;
import me.chubbyduck.canvas.elements.layout.Stack;
import me.chubbyduck.canvas.kitchensink.Kitchensink;
import me.chubbyduck.canvas.kitchensink.node.GunsmithIcons;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.layout.Insets;
import me.chubbyduck.canvas.layout.Justify;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.state.Scope;
import me.chubbyduck.canvas.state.State;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Shared weapon catalog, attachment stats math, and left-hand Ore stats window for gunsmith demos.
 */
@NullMarked
final class GunsmithCatalog {

    static final int WINDOW_WIDTH = 140;
    static final int DEFAULT_GAP = 260;
    static final int MIN_GAP = 40;
    static final int MAX_GAP = 460;
    static final int GAP_STEP = 20;

    private static final int FACE_GREEN = 0x1D6E17;
    private static final int FACE_RED = 0xAD2323;

    private static final Map<GunsmithIcons.Slot, List<Attachment>> CATALOG = createCatalog();

    private GunsmithCatalog() {
    }

    private static Map<GunsmithIcons.Slot, List<Attachment>> createCatalog() {
        final Map<GunsmithIcons.Slot, List<Attachment>> map = new EnumMap<>(GunsmithIcons.Slot.class);
        map.put(GunsmithIcons.Slot.OPTIC, List.of(
            new Attachment("exps3", "EXPS3 全息", 950, 0, 0, 8, 2, 3, 2, 0, 2),
            new Attachment("t2", "T2 红点镜", 780, 0, 0, 5, 0, 6, 0, 0, 1),
            new Attachment("acog", "ACOG 4倍镜", 1850, 0, 0, 16, 4, -7, 14, 0, 4),
            new Attachment("razor", "Razor 1-6x", 2400, 0, 0, 20, 6, -10, 18, 0, 5)
        ));
        map.put(GunsmithIcons.Slot.MUZZLE, List.of(
            new Attachment("socom", "SOCOM 消音器", 1450, 4, -20, 4, 10, -5, 10, 0, 4),
            new Attachment("brake", "双室制退器", 920, 2, 0, 2, 16, -2, 4, 0, 2),
            new Attachment("flash", "三叉消焰器", 680, 0, 0, 6, 6, 2, 5, 0, 1),
            new Attachment("comp", "竞赛补偿器", 1280, 0, 30, 5, 14, 0, 2, 0, 2)
        ));
        map.put(GunsmithIcons.Slot.UNDERBARREL, List.of(
            new Attachment("rk2", "RK-2 垂直握把", 1100, 0, 0, 4, 15, -6, 0, 0, 2),
            new Attachment("angled", "AFG 斜角握把", 860, 0, 0, 5, 6, 9, 0, 0, 1),
            new Attachment("stubby", "短款战术握把", 940, 0, 0, 3, 10, 5, 0, 0, 1),
            new Attachment("laser", "PEQ-15 激光器", 1320, 0, 0, 12, 2, 8, 4, 0, 2)
        ));
        map.put(GunsmithIcons.Slot.MAGAZINE, List.of());
        return Map.copyOf(map);
    }

    static List<Attachment> optionsFor(final GunsmithIcons.Slot slot) {
        return Objects.requireNonNull(CATALOG.get(slot), "Missing options for slot " + slot);
    }

    static Map<GunsmithIcons.Slot, Attachment> presetAssault() {
        final Map<GunsmithIcons.Slot, Attachment> map = new EnumMap<>(GunsmithIcons.Slot.class);
        map.put(GunsmithIcons.Slot.OPTIC, optionsFor(GunsmithIcons.Slot.OPTIC).get(0));
        map.put(GunsmithIcons.Slot.MUZZLE, optionsFor(GunsmithIcons.Slot.MUZZLE).get(1));
        map.put(GunsmithIcons.Slot.UNDERBARREL, optionsFor(GunsmithIcons.Slot.UNDERBARREL).get(0));
        return Map.copyOf(map);
    }

    static Map<GunsmithIcons.Slot, Attachment> presetStealth() {
        final Map<GunsmithIcons.Slot, Attachment> map = new EnumMap<>(GunsmithIcons.Slot.class);
        map.put(GunsmithIcons.Slot.OPTIC, optionsFor(GunsmithIcons.Slot.OPTIC).get(2));
        map.put(GunsmithIcons.Slot.MUZZLE, optionsFor(GunsmithIcons.Slot.MUZZLE).get(0));
        map.put(GunsmithIcons.Slot.UNDERBARREL, optionsFor(GunsmithIcons.Slot.UNDERBARREL).get(1));
        return Map.copyOf(map);
    }

    static Map<GunsmithIcons.Slot, Attachment> toggleAttachment(
        final Map<GunsmithIcons.Slot, Attachment> current,
        final GunsmithIcons.Slot slot,
        final Attachment target
    ) {
        final Map<GunsmithIcons.Slot, Attachment> next = new EnumMap<>(GunsmithIcons.Slot.class);
        next.putAll(current);
        final Attachment equipped = current.get(slot);
        if (equipped != null && equipped.id().equals(target.id())) {
            next.remove(slot);
        } else {
            next.put(slot, target);
        }
        return Map.copyOf(next);
    }

    static Map<GunsmithIcons.Slot, Attachment> equipAttachment(
        final Map<GunsmithIcons.Slot, Attachment> current,
        final GunsmithIcons.Slot slot,
        final Attachment target
    ) {
        final Map<GunsmithIcons.Slot, Attachment> next = new EnumMap<>(GunsmithIcons.Slot.class);
        next.putAll(current);
        next.put(slot, target);
        return Map.copyOf(next);
    }

    static Map<GunsmithIcons.Slot, Attachment> removeSlot(
        final Map<GunsmithIcons.Slot, Attachment> current,
        final GunsmithIcons.Slot slot
    ) {
        if (!current.containsKey(slot)) {
            return current;
        }
        final Map<GunsmithIcons.Slot, Attachment> next = new EnumMap<>(GunsmithIcons.Slot.class);
        next.putAll(current);
        next.remove(slot);
        return Map.copyOf(next);
    }

    static Node floatingWindow(
        final int width,
        final NodeLike header,
        final NodeLike body,
        final NodeLike footer
    ) {
        return Stack.builder()
            .align(Align.STRETCH, Align.STRETCH)
            .add(Panel.builder().build())
            .add(Column.builder()
                .gap(0)
                .align(Align.STRETCH)
                .add(header)
                .add(Column.builder().padding(Insets.of(5, 6, 6, 6)).align(Align.STRETCH).add(body).build().grow(1))
                .add(footer)
                .build())
            .build()
            .width(width);
    }

    static Node buildStatsWindow(
        final Scope scope,
        final Weapon currentWeapon,
        final State<Weapon> weapon,
        final Map<GunsmithIcons.Slot, Attachment> equipped,
        final Stats stats,
        final int gap,
        final State<Integer> centerGap
    ) {
        final Node leftBody = Column.builder()
            .gap(4)
            .align(Align.STRETCH)
            .add(Row.builder()
                .justify(Justify.SPACE_BETWEEN)
                .align(Align.CENTER)
                .add(Text.title(currentWeapon.shortName()))
                .add(Text.of(Component.text(currentWeapon.caliber(), TextColor.color(0xD89A3C))))
                .build())
            .add(Row.builder()
                .justify(Justify.SPACE_BETWEEN)
                .align(Align.CENTER)
                .add(Text.muted("已装 " + equipped.size() + "/" + GunsmithIcons.Slot.values().length))
                .add(Text.muted(String.format(Locale.ROOT, "%.1fkg", stats.weightTenths() / 10.0)))
                .build())
            .add(Divider.create())
            .add(ProgressBar.builder().label("伤害").base(currentWeapon.damage()).value(stats.damage()).max(100).build())
            .add(ProgressBar.builder().label("射速").base(currentWeapon.rpm()).value(stats.rpm()).max(1000).unit(" RPM").build())
            .add(ProgressBar.builder().label("精准度").base(currentWeapon.accuracy()).value(stats.accuracy()).max(100).build())
            .add(ProgressBar.builder().label("后坐控制").base(currentWeapon.recoil()).value(stats.recoil()).max(100).build())
            .add(ProgressBar.builder().label("操控速度").base(currentWeapon.handling()).value(stats.handling()).max(100).build())
            .add(ProgressBar.builder().label("有效射程").base(currentWeapon.range()).value(stats.range()).max(100).build())
            .add(Spacer.flexible())
            .add(Row.builder()
                .justify(Justify.SPACE_BETWEEN)
                .align(Align.CENTER)
                .add(Text.muted("间距"))
                .add(Row.builder()
                    .gap(2)
                    .align(Align.CENTER)
                    .add(Button.builder()
                        .label("-")
                        .minWidth(20)
                        .disabled(gap <= MIN_GAP)
                        .tooltip("缩小中间展示区间距 (-" + GAP_STEP + "px)")
                        .onClick(() -> centerGap.set(Math.max(MIN_GAP, gap - GAP_STEP)))
                        .build())
                    .add(Text.of(gap + "px").align(Align.CENTER).width(30))
                    .add(Button.builder()
                        .label("+")
                        .minWidth(20)
                        .disabled(gap >= MAX_GAP)
                        .tooltip("增大中间展示区间距 (+" + GAP_STEP + "px)")
                        .onClick(() -> centerGap.set(Math.min(MAX_GAP, gap + GAP_STEP)))
                        .build())
                    .build())
                .build())
            .add(Divider.create())
            .add(Row.builder()
                .justify(Justify.SPACE_BETWEEN)
                .align(Align.CENTER)
                .add(Row.builder()
                    .gap(3)
                    .align(Align.CENTER)
                    .add(Text.muted("弹容"))
                    .add(stats.magSize() == currentWeapon.magSize()
                        ? Text.title(stats.magSize() + "发")
                        : Text.of(Component.text(stats.magSize() + "发",
                            TextColor.color(stats.magSize() > currentWeapon.magSize() ? 0x35B832 : 0xD83B3B))))
                    .build())
                .add(Text.of(Component.text("$" + stats.cost(), TextColor.color(0xC9831C))))
                .build())
            .build()
            .grow(1);

        final Flex.Builder weaponFooter = Row.builder().gap(3).align(Align.CENTER);
        for (final Weapon candidate : Weapon.values()) {
            weaponFooter.add(Button.builder()
                .label(candidate.buttonLabel())
                .selected(candidate == currentWeapon)
                .tooltip("切换主武器：" + candidate.title())
                .onClick(() -> weapon.set(candidate))
                .build()
                .grow(1));
        }

        return floatingWindow(
            WINDOW_WIDTH,
            Header.builder().title("枪械属性").onBack(() -> Kitchensink.index().open(scope.viewer())).build(),
            leftBody,
            Footer.of(weaponFooter.build())
        );
    }

    enum Weapon {
        M4A1("M4A1", "M4A1", "M4A1 卡宾枪", "5.56x45", 58, 780, 66, 62, 70, 60, 30, 29),
        AK74M("AK74", "AK-74M", "AK-74M 步枪", "5.45x39", 64, 650, 62, 54, 62, 66, 30, 34),
        MP7A2("MP7", "MP7A2", "MP7A2 冲锋枪", "4.6x30", 46, 900, 60, 74, 82, 38, 40, 21);

        private final String buttonLabel;
        private final String shortName;
        private final String title;
        private final String caliber;
        private final int damage;
        private final int rpm;
        private final int accuracy;
        private final int recoil;
        private final int handling;
        private final int range;
        private final int magSize;
        private final int weightTenths;

        Weapon(
            final String buttonLabel,
            final String shortName,
            final String title,
            final String caliber,
            final int damage,
            final int rpm,
            final int accuracy,
            final int recoil,
            final int handling,
            final int range,
            final int magSize,
            final int weightTenths
        ) {
            this.buttonLabel = buttonLabel;
            this.shortName = shortName;
            this.title = title;
            this.caliber = caliber;
            this.damage = damage;
            this.rpm = rpm;
            this.accuracy = accuracy;
            this.recoil = recoil;
            this.handling = handling;
            this.range = range;
            this.magSize = magSize;
            this.weightTenths = weightTenths;
        }

        String buttonLabel() {
            return this.buttonLabel;
        }

        String shortName() {
            return this.shortName;
        }

        String title() {
            return this.title;
        }

        String caliber() {
            return this.caliber;
        }

        int damage() {
            return this.damage;
        }

        int rpm() {
            return this.rpm;
        }

        int accuracy() {
            return this.accuracy;
        }

        int recoil() {
            return this.recoil;
        }

        int handling() {
            return this.handling;
        }

        int range() {
            return this.range;
        }

        int magSize() {
            return this.magSize;
        }

        int weightTenths() {
            return this.weightTenths;
        }
    }

    record Attachment(
        String id,
        String name,
        int cost,
        int damage,
        int rpm,
        int accuracy,
        int recoil,
        int handling,
        int range,
        int magBonus,
        int weightTenths
    ) {
        Component compactSummary() {
            final TextComponent.Builder out = Component.text();
            int shown = 0;
            shown = appendCompact(out, "伤害", this.damage, shown);
            shown = appendCompact(out, "射速", this.rpm, shown);
            shown = appendCompact(out, "精准", this.accuracy, shown);
            shown = appendCompact(out, "后坐", this.recoil, shown);
            shown = appendCompact(out, "操控", this.handling, shown);
            shown = appendCompact(out, "射程", this.range, shown);
            if (shown < 2 && this.magBonus != 0) {
                appendCompact(out, "弹容", this.magBonus, shown);
            }
            return out.build();
        }

        private static int appendCompact(
            final TextComponent.Builder out,
            final String label,
            final int delta,
            final int count
        ) {
            if (delta == 0 || count >= 2) {
                return count;
            }
            if (count > 0) {
                out.append(Component.text(" "));
            }
            final String text = (delta > 0 ? "+" : "") + delta + label;
            out.append(Component.text(text, TextColor.color(delta > 0 ? FACE_GREEN : FACE_RED)));
            return count + 1;
        }

        Component tooltip(final boolean equipped) {
            final TextComponent.Builder out = Component.text()
                .append(Component.text(this.name, NamedTextColor.WHITE))
                .append(Component.text(equipped ? "  [点击卸下]" : "  [点击装配]",
                    equipped ? NamedTextColor.YELLOW : NamedTextColor.GREEN));
            this.appendStatLines(out);
            return out.build();
        }

        void appendStatLines(final TextComponent.Builder out) {
            appendTooltipLine(out, "伤害", this.damage, "");
            appendTooltipLine(out, "射速", this.rpm, " RPM");
            appendTooltipLine(out, "精准度", this.accuracy, "");
            appendTooltipLine(out, "后坐控制", this.recoil, "");
            appendTooltipLine(out, "操控速度", this.handling, "");
            appendTooltipLine(out, "有效射程", this.range, "");
            appendTooltipLine(out, "弹匣容量", this.magBonus, " 发");
        }

        private static void appendTooltipLine(
            final TextComponent.Builder out,
            final String label,
            final int delta,
            final String unit
        ) {
            if (delta == 0) {
                return;
            }
            out.append(Component.newline())
                .append(Component.text(label + "：", NamedTextColor.GRAY))
                .append(Component.text((delta > 0 ? "+" : "") + delta + unit,
                    delta > 0 ? NamedTextColor.GREEN : NamedTextColor.RED));
        }
    }

    record Stats(
        int damage,
        int rpm,
        int accuracy,
        int recoil,
        int handling,
        int range,
        int magSize,
        int weightTenths,
        int cost
    ) {
        static Stats compute(final Weapon weapon, final Map<GunsmithIcons.Slot, Attachment> equipped) {
            int damage = weapon.damage();
            int rpm = weapon.rpm();
            int accuracy = weapon.accuracy();
            int recoil = weapon.recoil();
            int handling = weapon.handling();
            int range = weapon.range();
            int magSize = weapon.magSize();
            int weightTenths = weapon.weightTenths();
            int cost = 0;
            for (final Attachment item : equipped.values()) {
                damage += item.damage();
                rpm += item.rpm();
                accuracy += item.accuracy();
                recoil += item.recoil();
                handling += item.handling();
                range += item.range();
                magSize += item.magBonus();
                weightTenths += item.weightTenths();
                cost += item.cost();
            }
            return new Stats(
                Math.clamp(damage, 1, 100),
                Math.clamp(rpm, 200, 1000),
                Math.clamp(accuracy, 1, 100),
                Math.clamp(recoil, 1, 100),
                Math.clamp(handling, 1, 100),
                Math.clamp(range, 1, 100),
                Math.clamp(magSize, 10, 100),
                Math.max(5, weightTenths),
                cost
            );
        }
    }
}
