package me.chubbyduck.canvas.kitchensink.pages;

import java.util.Locale;
import me.chubbyduck.canvas.elements.control.Button;
import me.chubbyduck.canvas.elements.control.Segmented;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.elements.display.Spacer;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.layout.Absolute;
import me.chubbyduck.canvas.elements.layout.Column;
import me.chubbyduck.canvas.elements.layout.Flex;
import me.chubbyduck.canvas.elements.layout.Row;
import me.chubbyduck.canvas.elements.layout.Stack;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.layout.Justify;
import me.chubbyduck.canvas.layout.Length;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.state.Scope;
import me.chubbyduck.canvas.state.State;
import org.jspecify.annotations.NullMarked;

/**
 * Pages for the containers: absolute positioning, flex, stack, nesting and offsets.
 */
@NullMarked
public final class LayoutPages {

    private LayoutPages() {
    }

    public static class AbsolutePage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            return PageChrome.page(scope, "绝对定位", "按精确像素坐标摆放并支持叠加；后添加的元素画在上层。",
                Absolute.builder()
                    .size(320, 110)
                    .add(Panel.builder().title("底层面板").build(), Absolute.at(0, 0).size(200, 80))
                    .add(Panel.builder().title("上层叠加面板").build(), Absolute.at(90, 30).size(220, 76))
                    .add(Button.of("坐标 (13, 57)", () -> {
                    }), Absolute.at(13, 57))
                    .add(Text.of("位于 (101, 53) 的文本"), Absolute.at(101, 53))
                    .build()
            );
        }
    }

    public static class FlexPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Justify> justify = scope.useState(Justify.START);
            final State<Align> align = scope.useState(Align.CENTER);
            final State<Boolean> wrap = scope.useState(false);
            final Flex.Builder demo = Row.builder()
                .width(Length.FILL)
                .height(48)
                .gap(3)
                .justify(justify.get())
                .align(align.get())
                .wrap(wrap.get());
            for (int i = 1; i <= (wrap.get() ? 9 : 4); i++) {
                demo.add(Button.of("项目 " + i, () -> {
                }).height(16 + (i % 3) * 4));
            }
            return PageChrome.page(scope, "弹性布局", "实时调整主轴对齐、交叉轴对齐与换行。",
                Segmented.<Justify>builder()
                    .options(Justify.values())
                    .label(option -> switch (option) {
                        case START -> "起点";
                        case CENTER -> "居中";
                        case END -> "终点";
                        case SPACE_BETWEEN -> "两端";
                        case SPACE_AROUND -> "环绕";
                    })
                    .value(justify)
                    .build(),
                Segmented.<Align>builder().options(Align.values()).label(option -> switch (option) {
                    case START -> "顶部";
                    case CENTER -> "居中";
                    case END -> "底部";
                    case STRETCH -> "拉伸";
                }).value(align).build(),
                Segmented.<Boolean>builder().options(false, true).label(wrapping -> wrapping ? "自动换行" : "单行不换").value(wrap).build(),
                Panel.builder().add(demo.build()).build(),
                Row.builder()
                    .width(Length.FILL)
                    .gap(3)
                    .add(Button.of("占比 1", () -> {
                    }).grow(1))
                    .add(Button.of("占比 2", () -> {
                    }).grow(2))
                    .add(Button.of("固定", () -> {
                    }))
                    .build()
            );
        }
    }

    public static class StackPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            return PageChrome.page(scope, "堆叠布局", "子元素在容器内分层叠放并对齐。",
                Stack.builder()
                    .add(Panel.builder().title("底层").build().fill())
                    .add(Stack.builder()
                        .center()
                        .add(Button.of("居中悬浮按钮", () -> {
                        }))
                        .build()
                        .fill())
                    .build()
                    .height(80)
                    .width(Length.FILL)
            );
        }
    }

    public static class NestedPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            return PageChrome.page(scope, "嵌套布局", "绝对定位内嵌弹性布局再内嵌绝对定位。",
                Absolute.builder()
                    .size(320, 100)
                    .add(Row.builder()
                        .gap(4)
                        .add(Panel.builder().title("弹性子项").add(Text.of("位于行内")).build())
                        .add(Absolute.builder()
                            .size(120, 60)
                            .add(Panel.builder().build(), Absolute.at(0, 0).size(120, 60))
                            .add(Text.of("行内绝对定位"), Absolute.at(7, 23))
                            .build())
                        .build(), Absolute.at(5, 5))
                    .build()
            );
        }
    }

    public static class OffsetPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            return PageChrome.page(scope, "偏移量", "offset(dx, dy) 单独偏移某个子节点，不影响兄弟元素排版。",
                Row.builder()
                    .gap(4)
                    .add(Button.of("甲", () -> {
                    }))
                    .add(Button.of("乙 下移五像素", () -> {
                    }).offset(0, 5))
                    .add(Button.of("丙", () -> {
                    }))
                    .build(),
                // Offsets don't take up layout space, so leave room for B's 5px shift.
                Spacer.of(0, 5)
            );
        }
    }

    /**
     * The same panel built twice: absolutely and with flex.
     */
    public static class AbsoluteVsFlexPage implements NodeLike {

        public static Node absoluteVersion() {
            return Absolute.builder()
                .size(150, 40)
                .add(Button.of("按钮一", () -> {
                }), Absolute.at(0, 0).size(70, 20))
                .add(Button.of("按钮二", () -> {
                }), Absolute.at(74, 0).size(70, 20))
                .add(Text.of("下方文字"), Absolute.at(0, 24))
                .build();
        }

        public static Node flexVersion() {
            return Column.builder()
                .width(150)
                .height(40)
                .gap(4)
                .add(Row.builder()
                    .gap(4)
                    .add(Button.of("按钮一", () -> {
                    }).width(70))
                    .add(Button.of("按钮二", () -> {
                    }).width(70))
                    .build())
                .add(Text.of("下方文字"))
                .build();
        }

        @Override
        public Node getNode(final Scope scope) {
            return PageChrome.page(scope, "绝对对比弹性", "左侧：绝对定位；右侧：弹性布局。两者最终外观一致。",
                Row.builder().gap(10).add(absoluteVersion()).add(flexVersion()).build()
            );
        }
    }
}
