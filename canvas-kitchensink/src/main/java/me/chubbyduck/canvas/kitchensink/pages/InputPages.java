package me.chubbyduck.canvas.kitchensink.pages;

import java.util.LinkedHashMap;
import java.util.Map;
import me.chubbyduck.canvas.elements.control.Toggle;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.elements.display.SettingRow;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.input.ActionBar;
import me.chubbyduck.canvas.elements.input.NativeInput;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.state.Scope;
import me.chubbyduck.canvas.state.State;
import org.jspecify.annotations.NullMarked;

/**
 * Pages for native inputs and how their values reach state.
 */
@NullMarked
public final class InputPages {

    private InputPages() {
    }

    public static class InputSyncPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<String> text = scope.useState("你好世界");
            final State<Boolean> check = scope.useState(false);
            final State<Integer> number = scope.useState(5);
            final State<String> option = scope.useState("b");
            final Map<String, String> options = new LinkedHashMap<>();
            options.put("a", "选项甲");
            options.put("b", "选项乙");
            options.put("c", "选项丙");
            return PageChrome.page(scope, "输入同步", "修改下方原生输入框并点击“应用”，输入值会同步到状态。",
                Panel.builder()
                    .title("当前状态")
                    .add(Text.of("文本 = " + text.get()))
                    .add(Text.of("勾选 = " + check.get() + "，滑条 = " + number.get() + "，选项 = " + option.get()))
                    .build(),
                NativeInput.text("文本输入", text),
                NativeInput.checkbox("复选框", check),
                NativeInput.slider("数值滑块", 0, 10, 1, number),
                NativeInput.options("单选项", options, option),
                ActionBar.builder().button("应用", () -> {
                }).build()
            );
        }
    }

    public static class MixedInputsPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Boolean> enabled = scope.useState(true);
            return PageChrome.page(scope, "混合输入", "图元开关与原生复选框绑定同一个状态。",
                Panel.builder()
                    .title("已启用：" + (enabled.get() ? "是" : "否"))
                    .add(SettingRow.builder().label("图元开关").description("点击立即生效并重绘。").control(Toggle.of(enabled)).build())
                    .add(Text.muted("下方原生复选框仅在点击“应用”时提交，先点图元开关会按上次同步值重绘。"))
                    .build(),
                NativeInput.checkbox("原生复选框", enabled),
                ActionBar.builder().button("应用", () -> {
                }).build()
            );
        }
    }
}
