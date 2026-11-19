package me.chubbyduck.canvas.kitchensink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import me.chubbyduck.canvas.Canvas;
import me.chubbyduck.canvas.asset.Theme;
import me.chubbyduck.canvas.core.atlas.StyledText;
import me.chubbyduck.canvas.core.dialog.GlyphCompiler;
import me.chubbyduck.canvas.core.render.DebugBox;
import me.chubbyduck.canvas.core.render.PaintedFrame;
import me.chubbyduck.canvas.core.render.Renderer;
import me.chubbyduck.canvas.core.render.ResolvedNode;
import me.chubbyduck.canvas.core.state.ScopeImpl;
import me.chubbyduck.canvas.core.state.StateStore;
import me.chubbyduck.canvas.elements.Nodes;
import me.chubbyduck.canvas.elements.Themes;
import me.chubbyduck.canvas.kitchensink.harness.Harness;
import me.chubbyduck.canvas.kitchensink.node.Flags;
import me.chubbyduck.canvas.kitchensink.node.Gauge;
import me.chubbyduck.canvas.kitchensink.node.GunsmithHudIcons;
import me.chubbyduck.canvas.kitchensink.node.GunsmithIcons;
import me.chubbyduck.canvas.kitchensink.pages.GunsmithHudPage;
import me.chubbyduck.canvas.kitchensink.pages.GunsmithPage;
import me.chubbyduck.canvas.kitchensink.pages.ReferenceSettingsPage;
import me.chubbyduck.canvas.layout.Rect;
import me.chubbyduck.canvas.layout.Size;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.pack.CanvasPack;
import me.chubbyduck.canvas.pack.CanvasPackBuilder;
import me.chubbyduck.canvas.session.Session;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@NullMarked
final class GunsmithPageTest {

    private static CanvasPack pack;

    @BeforeAll
    static void buildPack() {
        final CanvasPackBuilder builder = new CanvasPackBuilder()
            .registerTheme(Themes.ORE_DARK, Themes.ORE);
        for (final Class<? extends Node> type : Nodes.defaults()) {
            builder.register(type);
        }
        builder.register(Gauge.class)
            .register(Flags.class)
            .register(GunsmithIcons.class)
            .register(GunsmithHudIcons.class)
            .register(DebugBox.class);
        pack = builder.build();
    }

    private static String renderedText(final PaintedFrame frame) {
        final StringBuilder sb = new StringBuilder();
        for (final PaintedFrame.DrawOp op : frame.ops()) {
            if (op instanceof final PaintedFrame.TextOp text) {
                sb.append(text.text()).append('\n');
            }
        }
        return sb.toString();
    }

    private static PaintedFrame.Hit findHitByTooltipContains(final PaintedFrame frame, final String needle) {
        for (final PaintedFrame.Hit hit : frame.hits()) {
            final Component tooltip = hit.tooltip();
            if (tooltip != null && StyledText.plain(tooltip).contains(needle)) {
                return hit;
            }
        }
        throw new AssertionError("No hit with tooltip containing: " + needle);
    }

    private static void clickByTooltipContains(final PaintedFrame frame, final String needle) {
        findHitByTooltipContains(frame, needle).onClick().run();
    }

    private static boolean hasExactTooltip(final PaintedFrame frame, final String expected) {
        for (final PaintedFrame.Hit hit : frame.hits()) {
            final Component tooltip = hit.tooltip();
            if (tooltip != null && StyledText.plain(tooltip).equals(expected)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTooltipContains(final PaintedFrame frame, final String needle) {
        for (final PaintedFrame.Hit hit : frame.hits()) {
            final Component tooltip = hit.tooltip();
            if (tooltip != null && StyledText.plain(tooltip).contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static void assertRegionClear(
        final PaintedFrame frame,
        final Theme theme,
        final Rect region,
        final String label
    ) {
        for (final PaintedFrame.DrawOp op : frame.ops()) {
            if (op instanceof final PaintedFrame.NineOp nine) {
                assertTrue(
                    nine.rect().intersect(region).isEmpty(),
                    label + " must stay clear, found NineOp at " + nine.rect()
                );
            } else if (op instanceof final PaintedFrame.SpriteOp sprite) {
                final Size size = pack.atlas().spriteSize(sprite.sprite().key(), theme.id());
                final Rect bounds = new Rect(sprite.x(), sprite.y(), size.width(), size.height());
                assertTrue(
                    bounds.intersect(region).isEmpty(),
                    label + " must stay clear, found SpriteOp at " + bounds
                );
            } else if (op instanceof final PaintedFrame.TextOp text) {
                final Rect bounds = new Rect(text.x(), text.y(), Math.max(1, text.text().length() * 4), 8);
                assertTrue(
                    bounds.intersect(region).isEmpty(),
                    label + " must stay clear, found TextOp \"" + text.text() + "\" at " + bounds
                );
            }
        }
    }

    @Test
    void rendersCleanlyAcrossThemesAndKeepsCenterTransparent() {
        final Harness harness = new Harness(pack);

        for (final Theme theme : new @Nullable Theme[]{Themes.ORE_DARK, Themes.ORE, null}) {
            final Harness.Result result = harness.render(new GunsmithPage(), theme, 0);
            assertEquals(List.of(), result.warnings(), "Warnings for theme " + (theme == null ? "plain" : theme.id()));
            final PaintedFrame frame = result.frame();
            if (theme == null || frame == null) {
                continue;
            }
            assertEquals(GunsmithPage.WIDTH, frame.width());
            assertRegionClear(frame, theme, new Rect(141, 0, 258, frame.height()), "Center corridor");
        }
    }

    @Test
    void supportsInteractiveSlotSwitchingMountingWeaponsAndPresets() {
        final GunsmithPage page = new GunsmithPage();
        final Canvas canvas = new Canvas(page);
        final Audience viewer = Harness.fakeViewer();
        final StateStore store = new StateStore();
        final Renderer renderer = new Renderer(pack.atlas(), pack.registered()::contains);
        final GlyphCompiler compiler = new GlyphCompiler(pack.atlas());
        final Session session = fakeSession(canvas, viewer);

        PaintedFrame frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertTrue(renderedText(frame).contains("M4A1"));

        // Cycle through all 4 attachment slots via SlotTab clicks.
        final List<String> slotTooltips = List.of("枪口：", "下挂：", "弹匣（未装配）", "瞄具：");
        for (final String tooltip : slotTooltips) {
            clickByTooltipContains(frame, tooltip);
            frame = renderOnce(page, store, session, renderer, compiler);
            assertEquals(List.of(), frame.warnings());
        }

        // Mount ACOG 4倍镜 on OPTIC and verify updated stat readout & delta.
        clickByTooltipContains(frame, "ACOG 4倍镜");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertTrue(renderedText(frame).contains("ACOG 4倍镜"));

        // Switch weapon to AK-74M and preset to stealth, then factory reset.
        clickByTooltipContains(frame, "切换主武器：AK-74M");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertTrue(renderedText(frame).contains("AK-74M"));

        clickByTooltipContains(frame, "应用消音精确配装方案");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertTrue(renderedText(frame).contains("已装 3/4"));

        clickByTooltipContains(frame, "恢复素枪默认配置");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertTrue(renderedText(frame).contains("已装 0/4"));
        assertFalse(renderedText(frame).contains("+10"));

        // Increase center gap: 260px -> 280px (width grows from 540 to 560).
        clickByTooltipContains(frame, "增大中间展示区间距");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertEquals(560, frame.width());
        assertTrue(renderedText(frame).contains("280px"));

        // Step up to MAX_GAP (460px -> width 740), then shrink back down to MIN_GAP (40px -> width 320).
        for (int i = 0; i < 9; i++) {
            clickByTooltipContains(frame, "增大中间展示区间距");
            frame = renderOnce(page, store, session, renderer, compiler);
            assertEquals(List.of(), frame.warnings());
        }
        assertEquals(740, frame.width());
        assertTrue(renderedText(frame).contains("460px"));

        for (int i = 0; i < 21; i++) {
            clickByTooltipContains(frame, "缩小中间展示区间距");
            frame = renderOnce(page, store, session, renderer, compiler);
            assertEquals(List.of(), frame.warnings());
        }
        assertEquals(320, frame.width());
        assertTrue(renderedText(frame).contains("40px"));

        final Rect minGapCorridor = new Rect(141, 0, 38, frame.height());
        boolean hasLeftWindow = false;
        boolean hasRightWindow = false;
        for (final PaintedFrame.DrawOp op : frame.ops()) {
            if (op instanceof final PaintedFrame.NineOp nine) {
                assertTrue(
                    nine.rect().intersect(minGapCorridor).isEmpty(),
                    "Corridor 141..179 must stay completely clear at 40px gap, found NineOp at " + nine.rect()
                );
                if (nine.rect().x() == 0) {
                    hasLeftWindow = true;
                }
                if (nine.rect().x() == 180) {
                    hasRightWindow = true;
                }
            }
        }
        assertTrue(hasLeftWindow, "Expected left window anchored at x=0");
        assertTrue(hasRightWindow, "Expected right window anchored at x=180");
    }

    @Test
    void gunsmithHudKeepsInvertedLViewportOpenAndSwapsBackpackItems() {
        assertTrue(
            new Size(18, 18).equals(pack.atlas().spriteSize(GunsmithHudIcons.attachmentIcon("exps3").key(), Themes.ORE_DARK.id()))
        );
        final Harness harness = new Harness(pack);
        for (final Theme theme : new @Nullable Theme[]{Themes.ORE_DARK, Themes.ORE, null}) {
            final Harness.Result result = harness.render(new GunsmithHudPage(), theme, 0);
            assertEquals(List.of(), result.warnings(), "Warnings for theme " + (theme == null ? "plain" : theme.id()));
            final PaintedFrame frame = result.frame();
            if (theme == null || frame == null) {
                continue;
            }
            assertEquals(GunsmithHudPage.WIDTH, frame.width());
            assertRegionClear(frame, theme, new Rect(141, 0, 280, frame.height()), "Center corridor");
            assertRegionClear(frame, theme, new Rect(400, 40, 117, frame.height() - 40), "Lower-right open viewport");
            for (final PaintedFrame.DrawOp op : frame.ops()) {
                if (op instanceof final PaintedFrame.TextOp text) {
                    assertTrue(text.x() < 400, "No static text should be painted in right HUD, found \"" + text.text() + "\" at x=" + text.x());
                }
            }
        }

        final GunsmithHudPage page = new GunsmithHudPage();
        final Canvas canvas = new Canvas(page);
        final Audience viewer = Harness.fakeViewer();
        final StateStore store = new StateStore();
        final Renderer renderer = new Renderer(pack.atlas(), pack.registered()::contains);
        final GlyphCompiler compiler = new GlyphCompiler(pack.atlas());
        final Session session = fakeSession(canvas, viewer);

        PaintedFrame frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertFalse(hasTooltipContains(frame, "关闭"));
        assertFalse(hasTooltipContains(frame, "价值"));
        assertFalse(hasTooltipContains(frame, "来自背包"));
        assertTrue(hasTooltipContains(frame, "瞄具：EXPS3 全息"));
        assertTrue(hasTooltipContains(frame, "ACOG 4倍镜  [点击装配]"));
        assertFalse(hasTooltipContains(frame, "EXPS3 全息  [点击装配]"));
        final Rect opticUnequipRect = findHitByTooltipContains(frame, "卸下瞄具").rect();
        assertTrue(
            opticUnequipRect.x() >= 446 && opticUnequipRect.right() <= 468 && opticUnequipRect.y() >= 24 && opticUnequipRect.y() < 38,
            "Expected OPTIC unequip glyph under slot 0 (446..468), was " + opticUnequipRect
        );

        // Equip ACOG from right backpack column -> replaces EXPS3 in top slot and returns EXPS3 to backpack.
        clickByTooltipContains(frame, "ACOG 4倍镜  [点击装配]");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertTrue(hasTooltipContains(frame, "瞄具：ACOG 4倍镜"));
        assertTrue(hasTooltipContains(frame, "EXPS3 全息  [点击装配]"));
        assertFalse(hasTooltipContains(frame, "ACOG 4倍镜  [点击装配]"));
        assertTrue(renderedText(frame).contains("+22"));

        // Unequip via inline ⊗ button -> hides ⊗ and returns ACOG to backpack.
        clickByTooltipContains(frame, "卸下瞄具");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertFalse(hasTooltipContains(frame, "卸下"), "Unequip glyph must be hidden when active slot is empty");
        assertTrue(hasExactTooltip(frame, "瞄具"), "Empty slot tooltip should show concise slot name only");
        assertTrue(hasTooltipContains(frame, "EXPS3 全息  [点击装配]"));
        assertTrue(hasTooltipContains(frame, "T2 红点镜  [点击装配]"));
        assertTrue(hasTooltipContains(frame, "ACOG 4倍镜  [点击装配]"));
        assertTrue(hasTooltipContains(frame, "Razor 1-6x  [点击装配]"));

        // Switch to muzzle slot in top bar (slot 1: 470..492) -> ⊗ appears under slot 1 and backpack updates.
        clickByTooltipContains(frame, "枪口");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        final Rect muzzleUnequipRect = findHitByTooltipContains(frame, "卸下枪口").rect();
        assertTrue(
            muzzleUnequipRect.x() >= 470 && muzzleUnequipRect.right() <= 492 && muzzleUnequipRect.y() >= 24 && muzzleUnequipRect.y() < 38,
            "Expected MUZZLE unequip glyph under slot 1 (470..492), was " + muzzleUnequipRect
        );
        assertTrue(hasTooltipContains(frame, "SOCOM 消音器  [点击装配]"));
        assertTrue(hasTooltipContains(frame, "三叉消焰器  [点击装配]"));
        assertTrue(hasTooltipContains(frame, "竞赛补偿器  [点击装配]"));

        // Switch to empty magazine slot -> no unequip glyph and no backpack items.
        clickByTooltipContains(frame, "弹匣");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertFalse(hasTooltipContains(frame, "卸下"));
        assertFalse(hasTooltipContains(frame, "[点击装配]"));

        // Shrink gap symmetrically via left stats panel adjuster.
        clickByTooltipContains(frame, "缩小中间展示区间距");
        frame = renderOnce(page, store, session, renderer, compiler);
        assertEquals(List.of(), frame.warnings());
        assertEquals(520, frame.width());
        assertTrue(renderedText(frame).contains("240px"));
    }

    @Test
    void collapsedFontPackEmitsOnlyRowBucketsAndShrinksZip() throws IOException {
        final Set<String> fontFiles = new HashSet<>();
        try (final ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(pack.zip()))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                final String name = entry.getName();
                if (name.startsWith("assets/canvas/font/") && name.endsWith(".json")) {
                    fontFiles.add(name);
                }
            }
        }
        assertEquals(
            Set.of(
                "assets/canvas/font/r0.json",
                "assets/canvas/font/r9.json",
                "assets/canvas/font/r18.json",
                "assets/canvas/font/t0.json",
                "assets/canvas/font/t9.json",
                "assets/canvas/font/t18.json"
            ),
            fontFiles
        );
        assertTrue(pack.zip().length < 350_000, "Collapsed font pack should be under 350 KB, was " + pack.zip().length);
    }

    @Test
    void registeredInKitchensinkAndAllPagesRenderInOreDark() {
        assertTrue(Kitchensink.page("gunsmith").isPresent());
        assertTrue(Kitchensink.page("gunsmith_hud").isPresent());
        final Harness harness = new Harness(pack);
        final Harness.Result settingsResult = harness.render(new ReferenceSettingsPage(), Themes.ORE_DARK, 0);
        assertEquals(List.of(), settingsResult.warnings());
        final PaintedFrame settingsFrame = settingsResult.frame();
        if (settingsFrame != null) {
            assertEquals(371, settingsFrame.width());
        }
        final Harness.Result indexResult = harness.render(new me.chubbyduck.canvas.kitchensink.pages.IndexPage(), Themes.ORE_DARK, 0);
        assertEquals(List.of(), indexResult.warnings());
        for (final Kitchensink.Page page : Kitchensink.pages()) {
            final Harness.Result result = harness.render(page.factory().get(), Themes.ORE_DARK, 0);
            assertFalse(result.compiled().dialog().body().isEmpty(), "Page " + page.id() + " rendered empty body");
        }
    }

    private static Session fakeSession(final Canvas canvas, final Audience viewer) {
        return new Session() {
            @Override
            public Canvas canvas() {
                return canvas;
            }

            @Override
            public Audience viewer() {
                return viewer;
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() {
            }

            @Override
            public void updateCanvas() {
            }
        };
    }

    private static PaintedFrame renderOnce(
        final NodeLike page,
        final StateStore store,
        final Session session,
        final Renderer renderer,
        final GlyphCompiler compiler
    ) {
        return renderOnce(page, store, session, renderer, compiler, 0);
    }

    private static PaintedFrame renderOnce(
        final NodeLike page,
        final StateStore store,
        final Session session,
        final Renderer renderer,
        final GlyphCompiler compiler,
        final int minWidth
    ) {
        store.beginRender();
        final ResolvedNode resolved = renderer.resolve(page, (path, owner) -> new ScopeImpl(store, path, owner, session));
        store.endRender();
        final PaintedFrame frame = renderer.paint(resolved, 0, 0, minWidth, 0, Themes.ORE_DARK, false);
        compiler.compile(frame, Component.text("test"), true, Themes.ORE_DARK.id(), "test", 1);
        return frame;
    }
}
