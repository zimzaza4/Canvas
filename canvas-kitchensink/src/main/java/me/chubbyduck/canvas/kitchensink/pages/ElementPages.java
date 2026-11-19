package me.chubbyduck.canvas.kitchensink.pages;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import me.chubbyduck.canvas.elements.control.ArrowButton;
import me.chubbyduck.canvas.elements.control.Button;
import me.chubbyduck.canvas.elements.control.Dropdown;
import me.chubbyduck.canvas.elements.control.Pager;
import me.chubbyduck.canvas.elements.control.Segmented;
import me.chubbyduck.canvas.elements.control.Slider;
import me.chubbyduck.canvas.elements.control.Stepper;
import me.chubbyduck.canvas.elements.control.Tabs;
import me.chubbyduck.canvas.elements.control.Toggle;
import me.chubbyduck.canvas.elements.display.Divider;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.elements.display.SettingRow;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.input.ActionBar;
import me.chubbyduck.canvas.elements.input.NativeInput;
import me.chubbyduck.canvas.elements.layout.Column;
import me.chubbyduck.canvas.elements.layout.Row;
import me.chubbyduck.canvas.kitchensink.node.Flags;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.state.Scope;
import me.chubbyduck.canvas.state.State;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.translation.GlobalTranslator;
import org.jspecify.annotations.NullMarked;

/**
 * One page per built-in element, showing each of its states.
 */
@NullMarked
public final class ElementPages {

    private ElementPages() {
    }

    enum Mode {
        ON,
        MINIMAL,
        OFF
    }

    public static class TextPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            return PageChrome.page(scope, "文本样式", "带样式的 Unicode 文本与字体。按 maxWidth 自动换行；含非 ASCII 的行会吸附到 9px 网格。",
                Panel.builder()
                    .title("基础样式")
                    .add(Text.of("普通文本"))
                    .add(Text.title("加粗标题"))
                    .add(Text.of(Component.text("乱码效果文本").decorate(TextDecoration.OBFUSCATED)))
                    .add(Text.muted("柔和说明文字"))
                    .add(Text.of("自定义颜色文本").color(0x629B51))
                    .add(Text.of("中文长句示例：测试字体排版与宽度计算"))
                    .add(Text.of(Component.text("混合字符示例：汉字 Привет مرحبا")))
                    .build(),
                Panel.builder()
                    .title("Adventure 组件")
                    .add(Text.of(Component.text("账户余额：")
                        .append(Component.text("1,200 金币", NamedTextColor.GREEN, TextDecoration.BOLD))
                        .append(Component.text(" (+5%)", NamedTextColor.GRAY, TextDecoration.ITALIC))))
                    .add(Text.of(Component.text()
                        .append(Component.text("下划线", Style.style(TextDecoration.UNDERLINED)))
                        .append(Component.text("、"))
                        .append(Component.text("删除线", Style.style(TextDecoration.STRIKETHROUGH)))
                        .append(Component.text("、"))
                        .append(Component.text("亮红色", NamedTextColor.RED))
                        .append(Component.text("与"))
                        .append(Component.text("天蓝色", NamedTextColor.AQUA))
                        .build())
                    )
                    .add(Text.of(GlobalTranslator.render(Component.translatable("..."), Locale.SIMPLIFIED_CHINESE)))
                    .add(Text.of(Component.text("随机闪烁字符").decoration(TextDecoration.OBFUSCATED, true)))
                    .add(Text.of(Component.text("附魔台字体：")
                        .append(Component.text("Standard Galactic").font(Key.key(Key.MINECRAFT_NAMESPACE, "alt")))))
                    .add(Text.of(Component.text("换行后样式也会继承：")
                        .append(Component.text("这整句亮紫色粗体文本在自动折行之后依然会保留完整的颜色和加粗效果。",
                            NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))))
                    .build(),
                Panel.builder()
                    .title("自动换行与对齐")
                    .add(Text.of("这一段文字会在达到两百像素宽时自动折行显示，用于验证中文断行与宽度统计是否准确。")
                        .maxWidth(200))
                    .add(Text.of("居中对齐文本").align(Align.CENTER))
                    .add(Text.of("右对齐文本").align(Align.END))
                    .build()
            );
        }
    }

    /**
     * Object components: atlas sprites and player heads, drawn by the client inline with text.
     */
    public static class ObjectsPage implements NodeLike {

        private static final Key GUI = Key.key("minecraft", "gui");

        private static Component block(final String name) {
            return Component.object(ObjectContents.sprite(Key.key("block/" + name)));
        }

        private static Component gui(final String sprite) {
            return Component.object(ObjectContents.sprite(GUI, Key.key(sprite)));
        }

        private static Component head(final String player) {
            return Component.object(ObjectContents.playerHead(player));
        }

        private static Component repeat(final Component part, final int times) {
            final var out = Component.text();
            for (int i = 0; i < times; i++) {
                out.append(part);
            }
            return out.build();
        }

        @Override
        public Node getNode(final Scope scope) {
            final State<Boolean> hearts = scope.useState(true);
            final Component you = scope.viewer().get(Identity.NAME)
                .map(ObjectsPage::head)
                .or(() -> scope.viewer().get(Identity.UUID).map(id -> Component.object(ObjectContents.playerHead(id))))
                .orElse(head("Steve"));
            final String name = scope.viewer().get(Identity.NAME).orElse("你");

            return PageChrome.page(scope, "对象组件", "由客户端内联绘制的图集精灵与玩家头像；带对象组件的行会吸附到 9px 行网格。",
                Panel.builder()
                    .title("图集精灵")
                    .add(Text.of(Component.text()
                        .append(block("diamond_block")).append(Component.text(" 钻石块  "))
                        .append(block("emerald_block")).append(Component.text(" 绿宝石块  "))
                        .append(block("gold_block")).append(Component.text(" 金块  "))
                        .append(block("oak_log")).append(Component.text(" 橡木原木  "))
                        .append(block("tnt_side")).append(Component.text(" TNT"))
                        .build()))
                    .add(Text.of(Component.text("使用铁镐挖掘 ")
                        .append(block("diamond_ore"))
                        .append(Component.text(" 可获得 "))
                        .append(Component.text("3 颗钻石", NamedTextColor.AQUA, TextDecoration.BOLD))
                        .append(Component.text("。"))))
                    .add(Text.of(Component.text("界面图集：", NamedTextColor.GRAY)
                        .append(repeat(gui("hud/heart/full"), 3))
                        .append(gui("hud/heart/half"))
                        .append(Component.text("  "))
                        .append(repeat(gui("hud/food_full"), 4))
                        .append(Component.text("  "))
                        .append(repeat(gui("hud/armor_full"), 2))))
                    .build(),
                Panel.builder()
                    .title("玩家头像")
                    .add(Text.of(Component.text()
                        .append(you)
                        .append(Component.text(" " + name, NamedTextColor.GREEN, TextDecoration.BOLD))
                        .append(Component.text("（你的皮肤）", NamedTextColor.GRAY))
                        .build()))
                    .add(Text.of(Component.text()
                        .append(head("Notch"))
                        .append(Component.text(" Notch 加入了游戏", NamedTextColor.GOLD))
                        .build()))
                    .add(Text.of(Component.text()
                        .append(Component.object(ObjectContents.playerHead().name("jeb_").hat(false).build()))
                        .append(Component.text(" <jeb_> 不渲染帽子外层"))
                        .build()))
                    .build(),
                Panel.builder()
                    .title("嵌入其他组件")
                    .add(SettingRow.builder()
                        .label(Component.text().append(gui("hud/heart/full")).append(Component.text(" 显示生命值")).build())
                        .description(Component.text("标签和描述本身也是文本组件，因此可与对象对齐。"))
                        .control(Toggle.of(hearts))
                        .build())
                    .build()
            );
        }
    }

    public static class IconPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            return PageChrome.page(scope, "图标", "由节点注册的精灵贴图，按原始尺寸绘制。",
                Panel.builder()
                    .title("箭头精灵（ArrowButton），支持任意奇像素偏移")
                    .add(Row.builder()
                        .gap(5)
                        .align(Align.CENTER)
                        .add(ArrowButton.left(() -> {
                        }))
                        .add(Text.of("箭头按钮"))
                        .add(ArrowButton.right(() -> {
                        }).sized(14))
                        .add(Text.of("14 像素"))
                        .build())
                    .build()
            );
        }
    }

    public static class PanelPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            return PageChrome.page(scope, "面板", "带描边的容器表面与可选标题栏；子元素按列堆叠。",
                Panel.builder().title("带标题面板").add(Text.of("面板正文内容")).build(),
                Panel.builder().add(Text.of("无标题面板")).build(),
                Panel.builder()
                    .title("嵌套面板")
                    .add(Panel.builder().title("内层面板").add(Text.muted("面板之间可以自由嵌套")).build())
                    .build()
            );
        }
    }

    public static class ButtonPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Integer> clicks = scope.useState(0);
            return PageChrome.page(scope, "按钮", "普通、选中和禁用三种状态（图元按钮无悬停态变化）。",
                Panel.builder()
                    .title("按钮状态")
                    .add(Row.builder()
                        .gap(4)
                        .add(Button.builder().label("普通按钮").onClick(() -> clicks.update(current -> current + 1)).tooltip("统计点击次数").build())
                        .add(Button.builder().label("已选中").selected(true).onClick(() -> clicks.update(current -> current + 1)).build())
                        .add(Button.builder().label("已禁用").disabled(true).build())
                        .build())
                    .add(Text.of("点击次数：" + clicks.get()))
                    .build(),
                Panel.builder()
                    .title("多种尺寸")
                    .add(Row.builder()
                        .gap(4)
                        .align(Align.CENTER)
                        .add(Button.of("加高按钮", () -> {
                        }).height(30))
                        .add(Button.of("加宽按钮", () -> {
                        }).width(120))
                        .add(Button.of("小", () -> {
                        }))
                        .build())
                    .build(),
                Panel.builder()
                    .title(Component.text("带样式").append(Component.text("标签", NamedTextColor.GREEN)))
                    .add(Row.builder()
                        .gap(4)
                        .add(Button.builder()
                            .label(Component.text("购买 ").append(Component.text("250 金币", NamedTextColor.DARK_GREEN, TextDecoration.BOLD)))
                            .tooltip(Component.text("花费 ").append(Component.text("250 金币", NamedTextColor.GREEN)))
                            .onClick(() -> clicks.update(current -> current + 1))
                            .build())
                        .add(Button.of(Component.text("删除", NamedTextColor.DARK_RED), () -> clicks.update(current -> current + 1)))
                        .build())
                    .add(SettingRow.builder()
                        .label(Component.text("稀有度"))
                        .description(Component.text("显示为 ").append(Component.text("史诗品质", NamedTextColor.LIGHT_PURPLE)))
                        .control(Toggle.of(clicks.get() % 2 == 0, enabled -> clicks.update(current -> current + 1))
                            .labels(Component.text("开启", NamedTextColor.GREEN), Component.text("关闭", NamedTextColor.RED)))
                        .build())
                    .build()
            );
        }
    }

    public static class SegmentedPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Mode> mode = scope.useState(Mode.ON);
            final State<String> size = scope.useState("中");
            return PageChrome.page(scope, "分段选择", "互斥单选开关条，绑定到状态。",
                Panel.builder()
                    .title("绑定到模式枚举")
                    .add(Segmented.<Mode>builder()
                        .options(Mode.values())
                        .label(option -> switch (option) {
                            case ON -> "开启";
                            case MINIMAL -> "精简";
                            case OFF -> "关闭";
                        })
                        .value(mode)
                        .build())
                    .add(Text.muted("当前选择：" + switch (mode.get()) {
                        case ON -> "开启";
                        case MINIMAL -> "精简";
                        case OFF -> "关闭";
                    }))
                    .build(),
                Panel.builder()
                    .title("受控模式（value + onChange）")
                    .add(Segmented.<String>builder()
                        .options("小", "中", "大", "超大")
                        .value(size.get(), size::set)
                        .build())
                    .build()
            );
        }
    }

    public static class TabsPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<String> tab = scope.useState("常规");
            final State<String> top = scope.useState("第一项");
            return PageChrome.page(scope, "选项卡", "支持侧边栏竖排与顶部横排两种样式。",
                Row.builder()
                    .gap(8)
                    .add(Tabs.<String>builder()
                        .tabs("常规", "界面", "音频")
                        .value(tab)
                        .buttonWidth(80)
                        .build())
                    .add(Column.builder()
                        .gap(6)
                        .add(Tabs.<String>builder().tabs("第一项", "第二项", "第三项").value(top).vertical(false).build())
                        .add(Text.of("侧栏：" + tab.get() + "，顶部：" + top.get()))
                        .build())
                    .build()
            );
        }
    }

    public static class StepperPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Integer> amount = scope.useState(3);
            return PageChrome.page(scope, "步进器", "左右箭头递增/递减数值，到边界时自动禁用。",
                Panel.builder()
                    .title("范围 0 到 5")
                    .add(Stepper.builder().value(amount).range(0, 5).format(value -> value + " / 5").build())
                    .build()
            );
        }
    }

    public static class SliderPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Integer> opacity = scope.useState(70);
            final State<Integer> fine = scope.useState(5);
            return PageChrome.page(scope, "滑块", "图元滑块：点击轨道任意位置（每步一个热区）或点箭头调节。",
                Panel.builder()
                    .title("0..100 步长 10，带数值标签")
                    .add(Slider.builder().value(opacity).range(0, 100).step(10).format(value -> value + "%").trackWidth(130).build())
                    .build(),
                Panel.builder()
                    .title("0..20 步长 1，隐藏箭头")
                    .add(Slider.builder().value(fine).range(0, 20).arrows(false).trackWidth(200).build())
                    .add(Text.muted("当前值：" + fine.get()))
                    .build()
            );
        }
    }

    public static class TogglePage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Boolean> moving = scope.useState(false);
            final State<Boolean> sound = scope.useState(true);
            return PageChrome.page(scope, "开关", "图元开关，点击开关任意区域切换状态。",
                Panel.builder()
                    .title("开关示例")
                    .add(Row.builder().gap(8).align(Align.CENTER).add(Text.of("动态背景")).add(Toggle.of(moving)).build())
                    .add(Row.builder().gap(8).align(Align.CENTER).add(Text.of("音效（无文字标签）")).add(Toggle.of(sound).labels("", "")).build())
                    .build()
            );
        }
    }

    public static class TextFieldPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<String> name = scope.useState("史蒂夫");
            return PageChrome.page(scope, "输入框", "原生文本输入框会显示在画布下方，点击“应用”后提交值。",
                Panel.builder().title("当前值").add(Text.of("名称：" + name.get())).build(),
                NativeInput.text("名称", name),
                ActionBar.builder().button("应用", () -> {
                }).build()
            );
        }
    }

    public static class DropdownPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Flags.Language> language = scope.useState(Flags.Language.PL);
            final State<String> fruit = scope.useState("苹果");
            final State<String> difficulty = scope.useState("normal");
            final Map<String, String> options = new LinkedHashMap<>();
            options.put("peaceful", "和平");
            options.put("easy", "简单");
            options.put("normal", "普通");
            options.put("hard", "困难");
            return PageChrome.page(scope, "下拉框",
                "自绘下拉框会盖在下方内容之上（空间不够则向上展开）；原生单选按钮则固定在画布下方。",
                Panel.builder()
                    .title("自绘下拉框")
                    .add(SettingRow.builder()
                        .label("语言")
                        .description("带图标：" + language.get().display())
                        .control(Dropdown.<Flags.Language>builder()
                            .options(Flags.Language.values())
                            .label(Flags.Language::display)
                            .icon(Flags::of)
                            .value(language)
                            .width(112)
                            .build())
                        .build())
                    .add(SettingRow.builder()
                        .label("水果")
                        .description("纯文本自适应宽度：" + fruit.get())
                        .control(Dropdown.<String>builder().options("苹果", "香蕉", "樱桃").value(fruit).build())
                        .build())
                    .build(),
                Panel.builder().title("原生选项按钮").add(Text.of("当前难度：" + difficulty.get())).build(),
                NativeInput.options("难度", options, difficulty),
                ActionBar.builder().button("应用", () -> {
                }).build()
            );
        }
    }

    public static class SettingRowPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Boolean> sidebar = scope.useState(true);
            final State<Integer> volume = scope.useState(50);
            return PageChrome.page(scope, "设置行", "左侧展示标题与说明，右侧放置任意控件。",
                Panel.builder()
                    .title("设置条目")
                    .add(SettingRow.builder().label("侧边栏").description("是否显示侧边栏信息。").control(Toggle.of(sidebar)).build())
                    .add(Divider.create())
                    .add(SettingRow.builder()
                        .label("主音量")
                        .description("这是一段会自动折行到第二行的较长中文说明文本。")
                        .control(Slider.builder().value(volume).range(0, 100).step(10).arrows(false).trackWidth(70).build())
                        .build())
                    .build()
            );
        }
    }

    public static class PagerPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Integer> page = scope.useState(0);
            return PageChrome.page(scope, "分页器", "逐页翻看内容而非纵向滚动。",
                Panel.builder()
                    .title("页面列表")
                    .add(Pager.builder()
                        .page(page)
                        .pages(Text.of("第一页内容"), Text.of("第二页内容"), Text.of("第三页（最后一页）"))
                        .build())
                    .build()
            );
        }
    }

    public static class ActionBarPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<String> last = scope.useState("尚未点击");
            return PageChrome.page(scope, "底部按钮", "画布下方由客户端原生渲染的页脚按钮。",
                Panel.builder().title("最近一次点击").add(Text.of(last.get())).build(),
                ActionBar.builder()
                    .button("重置", () -> last.set("点击了重置"))
                    .button("完成", "支持悬浮提示", 150, () -> last.set("点击了完成"))
                    .build()
            );
        }
    }
}
