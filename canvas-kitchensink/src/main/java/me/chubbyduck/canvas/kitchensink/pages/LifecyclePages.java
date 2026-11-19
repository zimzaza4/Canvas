package me.chubbyduck.canvas.kitchensink.pages;

import me.chubbyduck.canvas.Canvas;
import me.chubbyduck.canvas.CanvasApi;
import me.chubbyduck.canvas.elements.control.ArrowButton;
import me.chubbyduck.canvas.elements.control.Button;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.layout.Row;
import me.chubbyduck.canvas.kitchensink.Kitchensink;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.session.CloseReason;
import me.chubbyduck.canvas.session.OpenMode;
import me.chubbyduck.canvas.state.Scope;
import me.chubbyduck.canvas.state.State;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Pages for opening, reopening, navigating and closing.
 */
@NullMarked
public final class LifecyclePages {

    private LifecyclePages() {
    }

    /**
     * Hops out to chat and back: the canvas captured with {@code Canvas.current} reopens with its state intact.
     */
    public static class ReopenPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Integer> count = scope.useState(0);
            final State<String> name = scope.useState("（未设置）");
            return PageChrome.page(scope, "重开恢复", "先改动计数再去聊天输入，输入后会带着原状态重开此页面。",
                Panel.builder()
                    .title("计数 " + count.get() + "，名称 " + name.get())
                    .add(Row.builder()
                        .gap(4)
                        .add(Button.of("+1", () -> count.update(current -> current + 1)))
                        .add(Button.of("在聊天中输入", () -> {
                            final Canvas canvas = CanvasApi.getCurrentCanvas(scope.viewer()).orElseThrow();
                            Kitchensink.hooks().askChat(scope.viewer(), "请在聊天栏输入一个名字", answer -> {
                                name.set(answer);
                                canvas.open(scope.viewer());
                            });
                        }))
                        .add(Button.of("全新打开", () -> scope.canvas().open(scope.viewer(), OpenMode.FRESH)))
                        .build())
                    .add(Text.muted("执行 /ks reopen 也可以在外部命令中重开上次关闭的画布。"))
                    .build()
            );
        }
    }

    /**
     * Forward and back across canvases.
     */
    public static class NavigationPage implements NodeLike {

        private final int level;
        private final @Nullable Canvas previous;

        public NavigationPage(final int level, final @Nullable Canvas previous) {
            this.level = level;
            this.previous = previous;
        }

        @Override
        public Node getNode(final Scope scope) {
            final State<Integer> count = scope.useState(0);
            final var row = Row.builder().gap(4).align(Align.CENTER);
            if (this.previous != null) {
                row.add(ArrowButton.left(() -> this.previous.open(scope.viewer())));
                row.add(Text.of("返回"));
            }
            row.add(Button.of("计数 " + count.get(), () -> count.update(current -> current + 1)));
            if (this.level < 3) {
                row.add(Button.of("下一层", () -> {
                    final Canvas next = Kitchensink.decorate(
                        new Canvas(new NavigationPage(this.level + 1, scope.canvas())), "多级导航 " + (this.level + 1));
                    next.open(scope.viewer());
                }));
            }
            return PageChrome.page(scope, "多级导航（第 " + this.level + " 层）", "先点计数再跳转下一层后返回：计数状态会保留。",
                Panel.builder().title("第 " + this.level + " / 3 层").add(row.build()).build()
            );
        }
    }

    /**
     * Shows why this canvas last closed.
     */
    public static class ClosePage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final CloseReason last = Kitchensink.lastReason(scope.viewer());
            return PageChrome.page(scope, "关闭原因", "用不同方式关闭后再执行 /ks reopen，可查看上次关闭原因。",
                Panel.builder()
                    .title("上次关闭原因：" + (last == null ? "暂无记录" : last.name()))
                    .add(Row.builder()
                        .gap(4)
                        .add(Button.of("代码关闭", () -> scope.session().close()))
                        .add(Button.of("打开背包界面", () -> Kitchensink.hooks().openInventory(scope.viewer())))
                        .build())
                    .add(Text.muted("按 Esc 会记录 ESCAPE；打开其他页面会记录 REPLACED。"))
                    .build()
            );
        }
    }
}
