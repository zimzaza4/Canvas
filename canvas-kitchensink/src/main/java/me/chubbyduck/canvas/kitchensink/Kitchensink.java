package me.chubbyduck.canvas.kitchensink;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import me.chubbyduck.canvas.Canvas;
import me.chubbyduck.canvas.kitchensink.hooks.KitchensinkHooks;
import me.chubbyduck.canvas.kitchensink.pages.ElementPages;
import me.chubbyduck.canvas.kitchensink.pages.GaugePage;
import me.chubbyduck.canvas.kitchensink.pages.GunsmithPage;
import me.chubbyduck.canvas.kitchensink.pages.IndexPage;
import me.chubbyduck.canvas.kitchensink.pages.InputPages;
import me.chubbyduck.canvas.kitchensink.pages.LayoutPages;
import me.chubbyduck.canvas.kitchensink.pages.LifecyclePages;
import me.chubbyduck.canvas.kitchensink.pages.ReferenceSettingsPage;
import me.chubbyduck.canvas.kitchensink.pages.StatePages;
import me.chubbyduck.canvas.kitchensink.pages.StressPages;
import me.chubbyduck.canvas.kitchensink.pages.GunsmithHudPage;
import me.chubbyduck.canvas.node.NodeLike;
import me.chubbyduck.canvas.session.CloseReason;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * The page registry and the canvases built from it.
 */
@NullMarked
public final class Kitchensink {

    /**
     * Width every page canvas uses, in GUI pixels.
     */
    public static final int WIDTH = 330;

    private static final Map<String, Canvas> CANVASES = new ConcurrentHashMap<>();
    private static final Map<UUID, Canvas> LAST_CLOSED = new ConcurrentHashMap<>();
    private static final Map<UUID, CloseReason> LAST_REASON = new ConcurrentHashMap<>();
    private static final List<Page> PAGES = List.of(
        new Page("text", "文本样式", "基础组件", ElementPages.TextPage::new),
        new Page("objects", "对象组件", "基础组件", ElementPages.ObjectsPage::new),
        new Page("icon", "图标", "基础组件", ElementPages.IconPage::new),
        new Page("panel", "面板", "基础组件", ElementPages.PanelPage::new),
        new Page("button", "按钮", "基础组件", ElementPages.ButtonPage::new),
        new Page("segmented", "分段选择", "基础组件", ElementPages.SegmentedPage::new),
        new Page("tabs", "选项卡", "基础组件", ElementPages.TabsPage::new),
        new Page("stepper", "步进器", "基础组件", ElementPages.StepperPage::new),
        new Page("slider", "滑块", "基础组件", ElementPages.SliderPage::new),
        new Page("toggle", "开关", "基础组件", ElementPages.TogglePage::new),
        new Page("textfield", "输入框", "基础组件", ElementPages.TextFieldPage::new),
        new Page("dropdown", "下拉框", "基础组件", ElementPages.DropdownPage::new),
        new Page("settingrow", "设置行", "基础组件", ElementPages.SettingRowPage::new),
        new Page("pager", "分页器", "基础组件", ElementPages.PagerPage::new),
        new Page("actionbar", "底部按钮", "基础组件", ElementPages.ActionBarPage::new),
        new Page("gauge", "自定义节点", "基础组件", GaugePage::new),
        new Page("absolute", "绝对定位", "布局容器", LayoutPages.AbsolutePage::new),
        new Page("flex", "弹性布局", "布局容器", LayoutPages.FlexPage::new),
        new Page("stack", "堆叠布局", "布局容器", LayoutPages.StackPage::new),
        new Page("nested", "嵌套布局", "布局容器", LayoutPages.NestedPage::new),
        new Page("offset", "偏移量", "布局容器", LayoutPages.OffsetPage::new),
        new Page("absvsflex", "绝对对比弹性", "布局容器", LayoutPages.AbsoluteVsFlexPage::new),
        new Page("counter", "计数器", "状态管理", StatePages.CounterPage::new),
        new Page("batching", "批量更新", "状态管理", StatePages.BatchingPage::new),
        new Page("sharedprop", "共享状态", "状态管理", StatePages.SharedPropPage::new),
        new Page("keyedlist", "带键列表", "状态管理", StatePages.KeyedListPage::new),
        new Page("reopen", "重开恢复", "生命周期", LifecyclePages.ReopenPage::new),
        new Page("navigation", "多级导航", "生命周期", () -> new LifecyclePages.NavigationPage(1, null)),
        new Page("close", "关闭原因", "生命周期", LifecyclePages.ClosePage::new),
        new Page("inputsync", "输入同步", "原生输入", InputPages.InputSyncPage::new),
        new Page("mixedinputs", "混合输入", "原生输入", InputPages.MixedInputsPage::new),
        new Page("manyglyphs", "海量图元", "压力测试", StressPages.ManyGlyphsPage::new),
        new Page("manyhits", "海量热区", "压力测试", StressPages.ManyHitRegionsPage::new),
        new Page("reference", "设置界面", "综合示例", ReferenceSettingsPage::new),
        new Page("gunsmith", "枪械改装", "综合示例", GunsmithPage::new),
        new Page("gunsmith_hud", "枪械改装·浮窗", "综合示例", GunsmithHudPage::new)
    );
    private static volatile KitchensinkHooks hooks = KitchensinkHooks.NONE;

    private Kitchensink() {
    }

    public static List<Page> pages() {
        return PAGES;
    }

    public static Optional<Page> page(final String id) {
        return PAGES.stream().filter(page -> page.id().equals(id)).findFirst();
    }

    public static void hooks(final KitchensinkHooks value) {
        hooks = value;
    }

    public static KitchensinkHooks hooks() {
        return hooks;
    }

    /**
     * The index canvas.
     */
    public static Canvas index() {
        return CANVASES.computeIfAbsent("index", id -> decorate(new Canvas(new IndexPage()), "首页"));
    }

    /**
     * The canvas for a page.
     */
    public static Canvas canvas(final Page page) {
        return CANVASES.computeIfAbsent(page.id(), id -> decorate(new Canvas(page.factory().get()), page.title()));
    }

    /**
     * Adds the kitchensink's title, width and close tracking to a canvas.
     */
    public static Canvas decorate(final Canvas canvas, final String title) {
        return canvas
            .title(Component.text("Canvas 示例库：" + title))
            .onClose((viewer, reason) -> {
                final UUID id = viewer.get(Identity.UUID).orElse(null);
                if (id != null) {
                    LAST_CLOSED.put(id, canvas);
                    LAST_REASON.put(id, reason);
                }
            });
    }

    public static Optional<Canvas> lastClosed(final Audience viewer) {
        return viewer.get(Identity.UUID).map(LAST_CLOSED::get);
    }

    public static @Nullable CloseReason lastReason(final Audience viewer) {
        return viewer.get(Identity.UUID).map(LAST_REASON::get).orElse(null);
    }

    public static void forget(final UUID player) {
        LAST_CLOSED.remove(player);
        LAST_REASON.remove(player);
    }

    /**
     * A kitchensink page.
     */
    public record Page(String id, String title, String group, Supplier<NodeLike> factory) {
    }
}
