package org.cyclops.cyclopscore.infobook;

/**
 * Decides which parts of the path to a section fit on one line.
 * The first section of a path is the root of the book, the last one is the current section.
 *
 * @author rubensworks
 */
public class InfoBookBreadcrumbs {

    /**
     * @param current If the current section is shown.
     * @param hidden  The number of sections right after the root that are replaced by a single ellipsis.
     * @param index   If the position of the section among its siblings is shown.
     */
    public record Layout(boolean current, int hidden, boolean index) {
    }

    /**
     * Leaves out parts until the path fits: first the current section, which is also in the title,
     * then the sections between the root and the parent, and finally the index.
     *
     * @param widths         The widths of the section titles in the path.
     * @param separatorWidth The width of the separator between two parts that are shown.
     * @param ellipsisWidth  The width of the ellipsis that replaces hidden sections.
     * @param indexWidth     The room that the index needs, or zero if there is none.
     * @param available      The width of the line.
     * @return What to show. This may still be too wide if the root and the parent do not fit.
     */
    public static Layout fit(int[] widths, int separatorWidth, int ellipsisWidth, int indexWidth, int available) {
        Layout layout = new Layout(true, 0, true);
        for (boolean index : new boolean[]{true, false}) {
            int room = available - (index ? indexWidth : 0);
            layout = new Layout(true, 0, index);
            if (widths.length > 1 && getWidth(widths, separatorWidth, ellipsisWidth, layout) > room) {
                layout = new Layout(false, 0, index);
            }
            while (layout.hidden() < widths.length - 3 && getWidth(widths, separatorWidth, ellipsisWidth, layout) > room) {
                layout = new Layout(false, layout.hidden() + 1, index);
            }
            if (indexWidth == 0 || getWidth(widths, separatorWidth, ellipsisWidth, layout) <= room) {
                break;
            }
        }
        return layout;
    }

    /**
     * @param index  The index of a section in the path.
     * @param length The length of the path.
     * @param layout A layout.
     * @return If the section is shown.
     */
    public static boolean isShown(int index, int length, Layout layout) {
        return (index == 0 || index > layout.hidden()) && (layout.current() || index < length - 1);
    }

    public static int getWidth(int[] widths, int separatorWidth, int ellipsisWidth, Layout layout) {
        int width = layout.hidden() > 0 ? ellipsisWidth : 0;
        int parts = layout.hidden() > 0 ? 1 : 0;
        for (int i = 0; i < widths.length; i++) {
            if (isShown(i, widths.length, layout)) {
                width += widths[i];
                parts++;
            }
        }
        return width + Math.max(0, parts - 1) * separatorWidth;
    }

}
