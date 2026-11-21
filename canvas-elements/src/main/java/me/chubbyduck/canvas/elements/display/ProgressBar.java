package me.chubbyduck.canvas.elements.display;

import me.chubbyduck.canvas.asset.AssetRegistrar;
import me.chubbyduck.canvas.asset.NineSlice;
import me.chubbyduck.canvas.asset.NineSliceImage;
import me.chubbyduck.canvas.asset.NineSlicePainter;
import me.chubbyduck.canvas.elements.skin.OreSkins;
import me.chubbyduck.canvas.elements.skin.PixelCanvas;
import me.chubbyduck.canvas.layout.Insets;
import me.chubbyduck.canvas.layout.LayoutContext;
import me.chubbyduck.canvas.layout.Rect;
import me.chubbyduck.canvas.layout.Size;
import me.chubbyduck.canvas.node.Node;
import me.chubbyduck.canvas.paint.PaintContext;
import me.chubbyduck.canvas.paint.PlainContext;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Beveled progress/stat bar supporting a base value, comparison delta fill, quarter ticks, and custom skins.
 */
@NullMarked
public class ProgressBar extends Node {

    private static final int DEFAULT_MIN_WIDTH = 60;
    private static final int DEFAULT_TRACK_HEIGHT = 7;
    private static final int DEFAULT_LABEL_GAP = 10;

    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultTrack;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultBase;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultGain;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultLoss;
    @SuppressWarnings("NullAway.Init")
    private static NineSlice defaultTick;

    private final String label;
    private final int baseValue;
    private final int currentValue;
    private final int maxValue;
    private final String unit;
    private final @Nullable String displayValue;
    private final @Nullable String displayDelta;
    private final @Nullable String note;
    private final boolean lowerIsBetter;
    private final boolean showDelta;
    private final boolean showTicks;
    private final boolean valueBold;
    private final int minWidth;
    private final int trackHeight;
    private final int labelGap;
    private final @Nullable Integer labelColor;
    private final @Nullable Integer valueColor;
    private final @Nullable NineSlice trackSkin;
    private final @Nullable NineSlice baseSkin;
    private final @Nullable NineSlice gainSkin;
    private final @Nullable NineSlice lossSkin;
    private final @Nullable NineSlice tickSkin;

    private ProgressBar() {
        this.label = "";
        this.baseValue = 0;
        this.currentValue = 0;
        this.maxValue = 1;
        this.unit = "";
        this.displayValue = null;
        this.displayDelta = null;
        this.note = null;
        this.lowerIsBetter = false;
        this.showDelta = true;
        this.showTicks = true;
        this.valueBold = false;
        this.minWidth = DEFAULT_MIN_WIDTH;
        this.trackHeight = DEFAULT_TRACK_HEIGHT;
        this.labelGap = DEFAULT_LABEL_GAP;
        this.labelColor = null;
        this.valueColor = null;
        this.trackSkin = null;
        this.baseSkin = null;
        this.gainSkin = null;
        this.lossSkin = null;
        this.tickSkin = null;
    }

    private ProgressBar(final Builder builder) {
        this.label = builder.label;
        this.baseValue = builder.hasBase ? builder.baseValue : builder.value;
        this.currentValue = builder.value;
        this.maxValue = Math.max(1, builder.maxValue);
        this.unit = builder.unit;
        this.displayValue = builder.displayValue;
        this.displayDelta = builder.displayDelta;
        this.note = builder.note;
        this.lowerIsBetter = builder.lowerIsBetter;
        this.showDelta = builder.showDelta;
        this.showTicks = builder.showTicks;
        this.valueBold = builder.valueBold;
        this.minWidth = Math.max(20, builder.minWidth);
        this.trackHeight = Math.max(3, builder.trackHeight);
        this.labelGap = Math.max(7, builder.labelGap);
        this.labelColor = builder.labelColor;
        this.valueColor = builder.valueColor;
        this.trackSkin = builder.trackSkin;
        this.baseSkin = builder.baseSkin;
        this.gainSkin = builder.gainSkin;
        this.lossSkin = builder.lossSkin;
        this.tickSkin = builder.tickSkin;
    }

    public static Builder builder() {
        return new Builder();
    }

    private static NineSlicePainter beveledFill(final int color) {
        return beveledFill(color, 0.22f, 0.22f);
    }

    private static NineSlicePainter beveledFill(final int color, final float highlightAmount, final float shadeAmount) {
        return theme -> new NineSliceImage(
            PixelCanvas.canvas(1, 3)
                .set(0, 0, OreSkins.lighten(color, highlightAmount))
                .set(0, 1, color)
                .set(0, 2, OreSkins.darken(color, shadeAmount))
                .image(),
            Insets.of(1, 0, 1, 0)
        );
    }

    private static int ratioPixels(final int value, final int max, final int innerWidth) {
        return Math.clamp(Math.round(value * (float) innerWidth / max), 0, innerWidth);
    }

    @Override
    protected void register(final AssetRegistrar assets) {
        defaultTrack = assets.registerNineSlice(Key.key("canvas", "progress_bar/track"), theme -> {
            final var palette = theme.palette();
            final PixelCanvas pixels = PixelCanvas.canvas(5, 5)
                .fill(OreSkins.darken(palette.surfaceSunken(), 0.20f))
                .fill(1, 1, 3, 1, OreSkins.darken(palette.surfaceSunken(), 0.45f))
                .fill(1, 1, 1, 3, OreSkins.darken(palette.surfaceSunken(), 0.45f))
                .outline(palette.outline());
            return new NineSliceImage(pixels.image(), Insets.of(2, 2, 2, 2));
        });
        defaultBase = assets.registerNineSlice(
            Key.key("canvas", "progress_bar/fill_base"),
            beveledFill(0xFFF0F2F5, 0.30f, 0.18f)
        );
        defaultGain = assets.registerNineSlice(Key.key("canvas", "progress_bar/fill_gain"), beveledFill(0xFF47BC3B));
        defaultLoss = assets.registerNineSlice(Key.key("canvas", "progress_bar/fill_loss"), beveledFill(0xFFD94444));
        defaultTick = assets.registerNineSlice(
            Key.key("canvas", "progress_bar/tick"),
            theme -> new NineSliceImage(PixelCanvas.canvas(1, 1).fill(0x55000000).image(), Insets.NONE)
        );
    }

    @Override
    protected Size measure(final LayoutContext context) {
        return new Size(this.minWidth, this.labelGap + this.trackHeight);
    }

    @Override
    protected void paint(final PaintContext context) {
        final Rect rect = context.rect();
        final var palette = context.theme().palette();
        final boolean light = OreSkins.isLight(palette.surface());

        final int labelRgb = this.labelColor != null ? this.labelColor : palette.textMuted();
        final int valueRgb = this.valueColor != null ? this.valueColor : palette.text();

        context.text(this.label, rect.x(), rect.y(), labelRgb, false);

        final int delta = this.showDelta ? (this.currentValue - this.baseValue) : 0;
        final String primaryText = this.displayValue != null ? this.displayValue : (this.currentValue + this.unit);
        final var valueBuilder = Component.text()
            .append(Component.text(primaryText, TextColor.color(valueRgb)).decoration(TextDecoration.BOLD, this.valueBold));
        if (this.note != null && !this.note.isEmpty()) {
            valueBuilder.append(Component.text(this.note, TextColor.color(palette.textMuted())).decoration(TextDecoration.BOLD, false));
        }
        if (delta != 0) {
            final boolean beneficial = this.lowerIsBetter ? delta < 0 : delta > 0;
            final int deltaColor = beneficial
                ? (light ? 0x22781B : 0x55E855)
                : (light ? 0xC42B2B : 0xFF6464);
            final String signed = this.displayDelta != null
                ? this.displayDelta
                : ((delta > 0 ? "+" : "") + delta);
            valueBuilder.append(Component.text(" " + signed, TextColor.color(deltaColor)).decoration(TextDecoration.BOLD, false));
        }
        final Component valueText = valueBuilder.build();
        final int valueWidth = context.textWidth(valueText);
        context.text(valueText, Math.max(rect.x(), rect.right() - valueWidth), rect.y());

        final int barY = rect.y() + this.labelGap;
        context.nineSlice(this.trackSkin != null ? this.trackSkin : defaultTrack, new Rect(rect.x(), barY, rect.width(), this.trackHeight));

        final int innerX = rect.x() + 1;
        final int innerY = barY + 1;
        final int innerW = Math.max(0, rect.width() - 2);
        final int innerH = this.trackHeight - 2;
        if (innerW <= 0 || innerH <= 0) {
            return;
        }

        final NineSlice base = this.baseSkin != null ? this.baseSkin : defaultBase;
        final NineSlice gain = this.gainSkin != null ? this.gainSkin : defaultGain;
        final NineSlice loss = this.lossSkin != null ? this.lossSkin : defaultLoss;
        final NineSlice tick = this.tickSkin != null ? this.tickSkin : defaultTick;

        final int basePx = ratioPixels(this.baseValue, this.maxValue, innerW);
        final int currPx = ratioPixels(this.currentValue, this.maxValue, innerW);

        if (!this.showDelta || currPx == basePx) {
            if (currPx > 0) {
                context.nineSlice(base, new Rect(innerX, innerY, currPx, innerH));
            }
        } else if (currPx > basePx) {
            if (basePx > 0) {
                context.nineSlice(base, new Rect(innerX, innerY, basePx, innerH));
            }
            final int deltaPx = currPx - basePx;
            if (deltaPx > 0) {
                context.nineSlice(gain, new Rect(innerX + basePx, innerY, deltaPx, innerH));
            }
        } else {
            if (currPx > 0) {
                context.nineSlice(base, new Rect(innerX, innerY, currPx, innerH));
            }
            final int deltaPx = basePx - currPx;
            if (deltaPx > 0) {
                context.nineSlice(loss, new Rect(innerX + currPx, innerY, deltaPx, innerH));
            }
        }

        if (this.showTicks && innerW >= 16) {
            context.nineSlice(tick, new Rect(innerX + innerW / 4, innerY, 1, innerH));
            context.nineSlice(tick, new Rect(innerX + innerW / 2, innerY, 1, innerH));
            context.nineSlice(tick, new Rect(innerX + (innerW * 3) / 4, innerY, 1, innerH));
        }
    }

    @Override
    protected void plain(final PlainContext context) {
        final int delta = this.showDelta ? (this.currentValue - this.baseValue) : 0;
        final String primaryText = this.displayValue != null ? this.displayValue : (this.currentValue + this.unit);
        final String noteText = (this.note != null && !this.note.isEmpty()) ? this.note : "";
        final String signed = this.displayDelta != null
            ? this.displayDelta
            : ((delta > 0 ? "+" : "") + delta);
        final String suffix = delta == 0 ? "" : " (" + signed + ")";
        context.text(Component.text(this.label + ": " + primaryText + noteText + suffix));
    }

    public static final class Builder {

        private String label = "";
        private int baseValue;
        private boolean hasBase;
        private int value;
        private int maxValue = 100;
        private String unit = "";
        private @Nullable String displayValue;
        private @Nullable String displayDelta;
        private @Nullable String note;
        private boolean lowerIsBetter;
        private boolean showDelta = true;
        private boolean showTicks = true;
        private boolean valueBold;
        private int minWidth = DEFAULT_MIN_WIDTH;
        private int trackHeight = DEFAULT_TRACK_HEIGHT;
        private int labelGap = DEFAULT_LABEL_GAP;
        private @Nullable Integer labelColor;
        private @Nullable Integer valueColor;
        private @Nullable NineSlice trackSkin;
        private @Nullable NineSlice baseSkin;
        private @Nullable NineSlice gainSkin;
        private @Nullable NineSlice lossSkin;
        private @Nullable NineSlice tickSkin;

        private Builder() {
        }

        public Builder label(final String label) {
            this.label = label;
            return this;
        }

        public Builder base(final int baseValue) {
            this.baseValue = baseValue;
            this.hasBase = true;
            return this;
        }

        public Builder value(final int value) {
            this.value = value;
            return this;
        }

        public Builder max(final int maxValue) {
            this.maxValue = maxValue;
            return this;
        }

        public Builder unit(final String unit) {
            this.unit = unit;
            return this;
        }

        public Builder displayValue(final @Nullable String displayValue) {
            this.displayValue = displayValue;
            return this;
        }

        public Builder displayDelta(final @Nullable String displayDelta) {
            this.displayDelta = displayDelta;
            return this;
        }

        public Builder note(final @Nullable String note) {
            this.note = note;
            return this;
        }

        public Builder lowerIsBetter(final boolean lowerIsBetter) {
            this.lowerIsBetter = lowerIsBetter;
            return this;
        }

        public Builder showDelta(final boolean showDelta) {
            this.showDelta = showDelta;
            return this;
        }

        public Builder showTicks(final boolean showTicks) {
            this.showTicks = showTicks;
            return this;
        }

        public Builder valueBold(final boolean valueBold) {
            this.valueBold = valueBold;
            return this;
        }

        public Builder minWidth(final int minWidth) {
            this.minWidth = minWidth;
            return this;
        }

        public Builder trackHeight(final int trackHeight) {
            this.trackHeight = trackHeight;
            return this;
        }

        public Builder labelGap(final int labelGap) {
            this.labelGap = labelGap;
            return this;
        }

        public Builder labelColor(final @Nullable Integer labelColor) {
            this.labelColor = labelColor;
            return this;
        }

        public Builder valueColor(final @Nullable Integer valueColor) {
            this.valueColor = valueColor;
            return this;
        }

        public Builder trackSkin(final @Nullable NineSlice trackSkin) {
            this.trackSkin = trackSkin;
            return this;
        }

        public Builder baseSkin(final @Nullable NineSlice baseSkin) {
            this.baseSkin = baseSkin;
            return this;
        }

        public Builder gainSkin(final @Nullable NineSlice gainSkin) {
            this.gainSkin = gainSkin;
            return this;
        }

        public Builder lossSkin(final @Nullable NineSlice lossSkin) {
            this.lossSkin = lossSkin;
            return this;
        }

        public Builder tickSkin(final @Nullable NineSlice tickSkin) {
            this.tickSkin = tickSkin;
            return this;
        }

        public ProgressBar build() {
            return new ProgressBar(this);
        }
    }
}
