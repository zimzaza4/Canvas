package me.chubbyduck.canvas.kitchensink.pages;

import me.chubbyduck.canvas.elements.display.Panel;
import me.chubbyduck.canvas.elements.display.Text;
import me.chubbyduck.canvas.elements.layout.Column;
import me.chubbyduck.canvas.elements.layout.Flex;
import me.chubbyduck.canvas.elements.layout.Stack;
import me.chubbyduck.canvas.kitchensink.Kitchensink;
import me.chubbyduck.canvas.elements.display.Header;
import me.chubbyduck.canvas.layout.Align;
import me.chubbyduck.canvas.layout.Insets;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.state.Scope;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Common page frame with optional OreUI header/footer bars, kept in the example rather than forced by the UI library.
 */
@NullMarked
public final class PageChrome {

    private PageChrome() {
    }

    public static Node page(final Scope scope, final String title, final String note, final NodeLike... content) {
        final Flex.Builder body = Column.builder()
            .gap(6)
            .align(Align.STRETCH)
            .add(Text.muted(note).maxWidth(Kitchensink.WIDTH - 20));
        body.add(content);
        final Header header = Header.builder()
            .title(title)
            .onBack(() -> Kitchensink.index().open(scope.viewer()))
            .onClose(() -> scope.session().close())
            .build();
        return window(Kitchensink.WIDTH, header, body.build(), null);
    }

    /**
     * Frames content with an optional header and optional footer inside an OreUI window panel.
     */
    public static Node window(
        final int width,
        final @Nullable NodeLike header,
        final NodeLike body,
        final @Nullable NodeLike footer
    ) {
        final Flex.Builder frame = Column.builder().gap(0).align(Align.STRETCH);
        if (header != null) {
            frame.add(header);
        }
        frame.add(Column.builder().padding(Insets.of(5, 6, 6, 6)).align(Align.STRETCH).add(body).build());
        if (footer != null) {
            frame.add(footer);
        }
        return Stack.builder()
            .align(Align.STRETCH, Align.STRETCH)
            .add(Panel.builder().build())
            .add(frame.build())
            .build()
            .width(width);
    }

    /**
     * A full-size panel surface behind a page's content, so text never sits directly on the dialog's dark background.
     */
    public static Node surface(final int width, final NodeLike content) {
        return window(width, null, content, null);
    }
}
