package me.chubbyduck.canvas.kitchensink.pages;

import me.chubbyduck.canvas.elements.control.Stepper;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.layout.Row;
import me.chubbyduck.canvas.kitchensink.node.Gauge;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.state.Scope;
import me.chubbyduck.canvas.state.State;
import org.jspecify.annotations.NullMarked;

/**
 * Shows the kitchensink's own primitive, {@link Gauge}, which registers its textures itself.
 */
@NullMarked
public class GaugePage implements NodeLike {

    @Override
    public Node getNode(final Scope scope) {
        final State<Integer> level = scope.useState(5);
        return PageChrome.page(scope, "自定义节点", "刻度条继承自 Node，通过覆写 register(...) 在启动时注册自身贴图。",
            Panel.builder()
                .title("刻度条")
                .add(Row.builder()
                    .gap(8)
                    .align(Align.CENTER)
                    .add(new Gauge(level.get()))
                    .add(Stepper.builder().value(level).range(0, Gauge.LEVELS).build())
                    .build())
                .add(Text.muted("启动时根据当前主题绘制 9 张精灵贴图。"))
                .build()
        );
    }
}
