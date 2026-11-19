package me.chubbyduck.canvas.kitchensink.pages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import me.chubbyduck.canvas.elements.control.Button;
import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.layout.Column;
import me.chubbyduck.canvas.elements.layout.Flex;
import me.chubbyduck.canvas.elements.layout.Row;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.state.Scope;
import me.chubbyduck.canvas.state.State;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Pages for {@code useState}: updates, batching, passing state down, keyed children.
 */
@NullMarked
public final class StatePages {

    private StatePages() {
    }

    public static class CounterPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Integer> count = scope.useState(0);
            return PageChrome.page(scope, "计数器", "调用 set 与 update 会触发界面重绘。",
                Panel.builder()
                    .title("当前计数：" + count.get())
                    .add(Row.builder()
                        .gap(4)
                        .add(Button.of("-1", () -> count.update(current -> current - 1)))
                        .add(Button.of("+1", () -> count.update(current -> current + 1)))
                        .add(Button.of("归零", () -> count.set(0)))
                        .build())
                    .build()
            );
        }
    }

    /**
     * One click sets state ten times; the render counter should go up by exactly one.
     */
    public static class BatchingPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Integer> value = scope.useState(0);
            // A mutable holder in state: mutating it doesn't trigger a render, so it counts renders.
            final State<AtomicInteger> renders = scope.useState(AtomicInteger::new);
            final int renderCount = renders.get().incrementAndGet();
            return PageChrome.page(scope, "批量更新", "单次点击内调用十次更新，只会触发一次重绘。",
                Panel.builder()
                    .title("数值 " + value.get() + "，渲染次数 " + renderCount)
                    .add(Button.of("连续加十次", () -> {
                        for (int i = 0; i < 10; i++) {
                            value.update(current -> current + 1);
                        }
                    }))
                    .add(Text.muted("每次点击后渲染次数应只加 1，数值加 10。"))
                    .build()
            );
        }
    }

    public static class SharedPropPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<Integer> shared = scope.useState(0);
            return PageChrome.page(scope, "共享状态", "父节点状态传给两个子组件，任一修改双方同步更新。",
                Row.builder().gap(6).add(new Child("左侧组件", shared)).add(new Child("右侧组件", shared)).build()
            );
        }

        /**
         * A custom element receiving the parent's state as a constructor argument.
         */
        static class Child implements NodeLike {

            private final String name;
            private final State<Integer> shared;

            Child(final String name, final State<Integer> shared) {
                this.name = name;
                this.shared = shared;
            }

            @Override
            public Node getNode(final Scope scope) {
                return Panel.builder()
                    .title(this.name + "：" + this.shared.get())
                    .add(Button.of(this.name + " +1", () -> this.shared.update(current -> current + 1)))
                    .build();
            }
        }
    }

    /**
     * Each row has its own counter state; shuffling the keyed rows keeps each counter with its row.
     */
    public static class KeyedListPage implements NodeLike {

        @Override
        public Node getNode(final Scope scope) {
            final State<List<String>> order = scope.useState(List.of("苹果", "香蕉", "樱桃"));
            final Flex.Builder rows = Column.builder().gap(3).align(Align.STRETCH);
            for (final String item : order.get()) {
                rows.add(new Item(item));
            }
            return PageChrome.page(scope, "带键列表", "先点击几行累加次数再轮换顺序，计数会随键绑定保留在原条目上。",
                Button.of("轮换顺序", () -> {
                    final List<String> shuffled = new ArrayList<>(order.get());
                    Collections.rotate(shuffled, 1);
                    order.set(List.copyOf(shuffled));
                }),
                Panel.builder().add(rows.build()).build()
            );
        }

        static class Item implements NodeLike {

            private final String name;

            Item(final String name) {
                this.name = name;
            }

            @Override
            public Node getNode(final Scope scope) {
                final State<Integer> clicks = scope.useState(0);
                return Button.builder()
                    .label(this.name + " (" + clicks.get() + ")")
                    .onClick(() -> clicks.update(current -> current + 1))
                    .build();
            }

            @Override
            public @Nullable String key() {
                return this.name;
            }
        }
    }
}
