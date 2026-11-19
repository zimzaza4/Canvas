package me.chubbyduck.canvas.pack.internal;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import me.chubbyduck.canvas.core.atlas.GlyphAtlas;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Every generated glyph image, de-duplicated by content, with its codepoint.
 */
@NullMarked
public class GlyphTable {

    /**
     * First codepoint used for glyphs; U+E000..U+E0FF are reserved for space glyphs.
     */
    public static final int FIRST_GLYPH = 0xE100;
    private static final int BMP_PUA_END = 0xF8FF;
    private static final int PLANE15_START = 0xF0000;
    private static final int PLANE15_END = 0xFFFFD;

    private final Map<ContentKey, GlyphAtlas.Glyph> byContent = new HashMap<>();
    private final Map<Integer, BufferedImage> images = new HashMap<>();
    private final TreeMap<BucketKey, List<Integer>> byBucket = new TreeMap<>();
    private int next = FIRST_GLYPH;

    /**
     * Adds a band image (at most one row tall).
     */
    public GlyphAtlas.@Nullable Glyph add(final BufferedImage band) {
        return this.add(band, 1);
    }

    /**
     * Adds a band image at the given {@code oversample} scale (at most {@code ROW * oversample} pixels tall).
     */
    public GlyphAtlas.@Nullable Glyph add(final BufferedImage band, final int oversample) {
        if (oversample < 1) {
            throw new IllegalArgumentException("Oversample must be at least 1, got " + oversample);
        }
        final int cellHeight = GlyphAtlas.ROW * oversample;
        if (band.getHeight() > cellHeight) {
            throw new IllegalArgumentException("Band taller than a row: " + band.getHeight() + " > " + cellHeight);
        }
        final int opaque = ImageTools.opaqueWidth(band);
        if (opaque == 0) {
            return null;
        }
        final BufferedImage cell = ImageTools.crop(band, 0, 0, band.getWidth(), cellHeight);
        final ContentKey key = new ContentKey(oversample, ImageTools.Key.of(cell));
        final GlyphAtlas.Glyph existing = this.byContent.get(key);
        if (existing != null) {
            return existing;
        }
        final int codepoint = this.allocate();
        // Matches Minecraft BitmapProvider: (int)(0.5 + actualGlyphWidth * (row / cellHeight)) + 1.
        final int advance = (int) (0.5 + (double) opaque / oversample) + 1;
        final GlyphAtlas.Glyph glyph = new GlyphAtlas.Glyph(codepoint, advance);
        this.byContent.put(key, glyph);
        this.images.put(codepoint, cell);
        this.byBucket.computeIfAbsent(new BucketKey(oversample, cell.getWidth()), unused -> new ArrayList<>()).add(codepoint);
        return glyph;
    }

    private int allocate() {
        int codepoint = this.next++;
        if (codepoint > BMP_PUA_END && codepoint < PLANE15_START) {
            codepoint = PLANE15_START;
            this.next = codepoint + 1;
        }
        if (codepoint > PLANE15_END) {
            throw new IllegalStateException("Out of private-use codepoints: too many glyphs");
        }
        return codepoint;
    }

    /**
     * Lays the glyphs out in sheets.
     */
    public List<Sheet> sheets() {
        final List<Sheet> sheets = new ArrayList<>();
        for (final Map.Entry<BucketKey, List<Integer>> entry : this.byBucket.entrySet()) {
            final BucketKey bucket = entry.getKey();
            final int cellWidth = bucket.cellWidth();
            final int oversample = bucket.oversample();
            final int columns = Math.clamp(1024 / cellWidth, 1, 16);
            final int perSheet = columns * 16;
            final List<Integer> codepoints = entry.getValue();
            for (int start = 0; start < codepoints.size(); start += perSheet) {
                final List<Integer> chunk = codepoints.subList(start, Math.min(codepoints.size(), start + perSheet));
                sheets.add(this.sheet(sheets.size(), oversample, cellWidth, columns, chunk));
            }
        }
        return sheets;
    }

    private Sheet sheet(
        final int index,
        final int oversample,
        final int cellWidth,
        final int columns,
        final List<Integer> codepoints
    ) {
        final int cellHeight = GlyphAtlas.ROW * oversample;
        final int rows = Math.ceilDiv(codepoints.size(), columns);
        final BufferedImage image = new BufferedImage(
            cellWidth * columns, cellHeight * rows, BufferedImage.TYPE_INT_ARGB);
        final List<String> chars = new ArrayList<>(rows);
        for (int row = 0; row < rows; row++) {
            final StringBuilder line = new StringBuilder();
            for (int column = 0; column < columns; column++) {
                final int indexInSheet = row * columns + column;
                if (indexInSheet >= codepoints.size()) {
                    line.append('\u0000');
                    continue;
                }
                final int codepoint = codepoints.get(indexInSheet);
                line.appendCodePoint(codepoint);
                image.getGraphics().drawImage(this.images.get(codepoint), column * cellWidth, row * cellHeight, null);
            }
            chars.add(line.toString());
        }
        return new Sheet("font/sheet_" + index + ".png", image, chars);
    }

    private record ContentKey(int oversample, ImageTools.Key image) {
    }

    private record BucketKey(int oversample, int cellWidth) implements Comparable<BucketKey> {

        @Override
        public int compareTo(final BucketKey other) {
            final int cmp = Integer.compare(this.oversample, other.oversample);
            return cmp != 0 ? cmp : Integer.compare(this.cellWidth, other.cellWidth);
        }
    }

    /**
     * A texture holding a grid of glyphs.
     */
    public record Sheet(String path, BufferedImage image, List<String> chars) {
    }
}
