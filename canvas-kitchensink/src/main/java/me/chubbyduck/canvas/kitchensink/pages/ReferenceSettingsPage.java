package me.chubbyduck.canvas.kitchensink.pages;

import java.util.List;
import me.chubbyduck.canvas.Canvas;
import me.chubbyduck.canvas.elements.control.ArrowButton;
import me.chubbyduck.canvas.elements.control.Button;
import me.chubbyduck.canvas.elements.control.Dropdown;
import me.chubbyduck.canvas.elements.control.Segmented;
import me.chubbyduck.canvas.elements.control.Slider;
import me.chubbyduck.canvas.elements.control.Stepper;
import me.chubbyduck.canvas.elements.control.Tabs;
import me.chubbyduck.canvas.elements.control.Toggle;
import me.chubbyduck.canvas.elements.display.Divider;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.elements.display.SettingRow;
import me.chubbyduck.canvas.elements.display.Spacer;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.layout.Column;
import me.chubbyduck.canvas.elements.layout.Row;
import me.chubbyduck.canvas.kitchensink.Kitchensink;
import me.chubbyduck.canvas.kitchensink.node.Flags;
import me.chubbyduck.canvas.kitchensink.node.Gauge;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.state.Scope;
import me.chubbyduck.canvas.state.State;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.jspecify.annotations.NullMarked;

/**
 * An OreUI-style settings screen: sidebar tabs, and on the "Interface" tab a game-settings screen that uses as many
 * elements as possible (dropdown with icons, segmented buttons, stepper, slider, toggles, the custom Gauge, styled
 * text, buttons, divider).
 */
@NullMarked
public class ReferenceSettingsPage implements NodeLike {

    public static final int WIDTH = Canvas.MAX_WIDTH;

    /**
     * Minimum height: the tallest tab's (Interface) natural height, so every tab opens the same size and the sidebar
     * (and Reset) never moves.
     */
    public static final int HEIGHT = 378;

    private static final List<String> TABS = List.of(
        "常规", "界面", "通知", "资源包", "扩展", "语言");
    private static final List<String> DIFFICULTIES = List.of("和平", "简单", "普通", "困难");
    private static final int XP_GOAL = 5000;

    @Override
    public Node getNode(final Scope scope) {
        final State<String> tab = scope.useState("界面");
        final State<Flags.Language> language = scope.useState(Flags.Language.PL);
        final State<String> units = scope.useState("公制");
        final State<Integer> difficulty = scope.useState(2);
        final State<Integer> renderDistance = scope.useState(12);
        final State<Boolean> autoJump = scope.useState(false);
        final State<Boolean> subtitles = scope.useState(true);
        final State<Integer> experience = scope.useState(3400);
        final State<Boolean> claimed = scope.useState(false);
        final State<Integer> stamina = scope.useState(5);

        final Runnable reset = () -> {
            language.set(Flags.Language.PL);
            units.set("公制");
            difficulty.set(2);
            renderDistance.set(12);
            autoJump.set(false);
            subtitles.set(true);
            experience.set(3400);
            claimed.set(false);
            stamina.set(5);
        };

        final NodeLike content = tab.get().equals("界面")
            ? this.interfaceTab(language, units, difficulty, renderDistance, autoJump, subtitles, experience, claimed, stamina)
            : Panel.builder().title(tab.get()).add(Text.muted("此分类暂无可配置项。")).build().grow(1);

        // The right column follows the sidebar's grid: a 20px title row level with the search
        // button, then the cards starting level with the first tab, ending level with Reset.
        // grow(1): fill the whole page height, so Reset stays at the bottom even when a tab's
        // content is shorter than the canvas (which never shrinks while open).
        return PageChrome.surface(WIDTH, Row.builder()
            .grow(1)
            .gap(6)
            .align(Align.STRETCH)
            .add(Column.builder()
                .width(84)
                .gap(2)
                .align(Align.STRETCH)
                .add(Row.builder()
                    .gap(2)
                    .align(Align.CENTER)
                    .add(ArrowButton.left(() -> Kitchensink.index().open(scope.viewer())))
                    .add(Button.builder().label("搜索...").build().grow(1))
                    .build())
                .add(Spacer.of(0, 4))
                .add(Tabs.<String>builder().tabs(TABS).value(tab).build())
                .add(Spacer.flexible())
                .add(Button.builder().label("重置").tooltip("恢复所有默认设置").onClick(reset).build())
                .build())
            .add(Column.builder()
                .grow(1)
                .gap(2)
                .align(Align.STRETCH)
                .add(Row.builder().height(20).align(Align.CENTER).add(Text.of(tab.get())).build())
                .add(Spacer.of(0, 4))
                .add(content)
                .build())
            .build()).minHeight(HEIGHT);
    }

    private NodeLike interfaceTab(
        final State<Flags.Language> language,
        final State<String> units,
        final State<Integer> difficulty,
        final State<Integer> renderDistance,
        final State<Boolean> autoJump,
        final State<Boolean> subtitles,
        final State<Integer> experience,
        final State<Boolean> claimed,
        final State<Integer> stamina
    ) {
        final Panel region = Panel.builder()
            .title("语言与地区")
            .add(SettingRow.builder()
                .label("语言")
                .control(Dropdown.<Flags.Language>builder()
                    .options(Flags.Language.values())
                    .label(Flags.Language::display)
                    .icon(Flags::of)
                    .value(language)
                    .width(112)
                    .build())
                .build())
            .add(SettingRow.builder()
                .label("单位制")
                .control(Segmented.<String>builder().options("公制", "英制").value(units).build())
                .build())
            .add(SettingRow.builder()
                .label("显示字幕")
                .control(Toggle.of(subtitles))
                .build())
            .build();

        final int level = 12 + experience.get() / XP_GOAL;
        final Panel profile = Panel.builder()
            .title("个人资料")
            .add(Row.builder()
                .gap(6)
                .align(Align.CENTER)
                .add(Text.of(Component.text("等级 " + level, NamedTextColor.GREEN, TextDecoration.BOLD)))
                .add(Text.of(Component.text(String.format("%,d", experience.get() % XP_GOAL))
                    .append(Component.text(String.format(" / %,d 经验", XP_GOAL), NamedTextColor.GRAY))))
                .build())
            .add(Row.builder()
                .gap(6)
                .align(Align.CENTER)
                .add(Text.muted("体力值"))
                .add(new Gauge(stamina.get()))
                .add(Stepper.builder().value(stamina).range(0, Gauge.LEVELS).valueWidth(14).build())
                .build())
            .add(Divider.create())
            .add(Row.builder()
                .gap(4)
                .add(Button.builder()
                    .label(claimed.get() ? "已领取" : "领取奖励")
                    .selected(!claimed.get())
                    .disabled(claimed.get())
                    .tooltip("一次性 +1,000 经验")
                    .onClick(() -> {
                        claimed.set(true);
                        experience.update(current -> current + 1000);
                    })
                    .build()
                    .grow(1))
                .add(Button.builder()
                    .label("+250 经验")
                    .onClick(() -> experience.update(current -> current + 250))
                    .build())
                .build())
            .build();

        final Panel gameplay = Panel.builder()
            .title("游戏性")
            .add(SettingRow.builder()
                .label("游戏难度")
                .description("影响怪物伤害与饥饿消耗速度。")
                .control(Stepper.builder()
                    .value(difficulty)
                    .range(0, DIFFICULTIES.size() - 1)
                    .format(DIFFICULTIES::get)
                    .valueWidth(50)
                    .build())
                .build())
            .add(SettingRow.builder()
                .label("渲染距离")
                .description("控制客户端最远渲染多少区块。")
                .control(Slider.builder()
                    .value(renderDistance)
                    .range(2, 32)
                    .step(2)
                    .format(chunks -> chunks + " 区块")
                    .trackWidth(72)
                    .build())
                .build())
            .add(SettingRow.builder()
                .label("自动跳跃")
                .description("靠近一格高方块时自动跳上，无需按跳跃键。")
                .control(Toggle.of(autoJump))
                .build())
            .build();

        return Column.builder()
            .grow(1)
            .gap(4)
            .align(Align.STRETCH)
            .add(region.grow(1))
            .add(profile.grow(1))
            .add(gameplay.grow(1))
            .build();
    }
}
