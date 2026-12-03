package me.chubbyduck.canvas.core.atlas;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class StyledTextTest {

    @Test
    void runsFlattenStandardComponentsWithoutToBuilder() {
        Component root = Component.text("Hi ")
            .color(NamedTextColor.GOLD)
            .append(Component.keybind("key.jump").decorate(TextDecoration.BOLD))
            .append(Component.translatable("menu.title", "Settings"))
            .append(Component.translatable("menu.raw"))
            .append(Component.selector("@p"));

        var runs = StyledText.runs(root);
        assertEquals(5, runs.size());
        assertEquals("Hi ", runs.get(0).text());
        assertEquals(NamedTextColor.GOLD, runs.get(0).style().color());
        assertEquals("key.jump", runs.get(1).text());
        assertTrue(runs.get(1).bold());
        assertEquals("Settings", runs.get(2).text());
        assertEquals("menu.raw", runs.get(3).text());
        assertEquals("@p", runs.get(4).text());
        assertTrue(StyledText.width(root) > 0);
        assertFalse(StyledText.wrap(root, 40).isEmpty());
    }
}
