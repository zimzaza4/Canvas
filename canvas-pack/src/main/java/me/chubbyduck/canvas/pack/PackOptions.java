package me.chubbyduck.canvas.pack;

import org.jspecify.annotations.NullMarked;

/**
 * Resource pack metadata and options.
 */
@NullMarked
public record PackOptions(
    int minFormat,
    int maxFormat,
    String description,
    boolean hideFocusOutline,
    boolean hideDialogBlur,
    boolean hideDialogWarning
) {

    public static final PackOptions DEFAULT = new PackOptions(63, 97, "Canvas UI", true, true, true);

    public PackOptions(final int minFormat, final int maxFormat, final String description, final boolean hideFocusOutline) {
        this(minFormat, maxFormat, description, hideFocusOutline, true, true);
    }

    public PackOptions withHideFocusOutline(final boolean hide) {
        return new PackOptions(this.minFormat, this.maxFormat, this.description, hide, this.hideDialogBlur, this.hideDialogWarning);
    }

    public PackOptions withHideDialogBlur(final boolean hide) {
        return new PackOptions(this.minFormat, this.maxFormat, this.description, this.hideFocusOutline, hide, this.hideDialogWarning);
    }

    public PackOptions withHideDialogWarning(final boolean hide) {
        return new PackOptions(this.minFormat, this.maxFormat, this.description, this.hideFocusOutline, this.hideDialogBlur, hide);
    }
}
