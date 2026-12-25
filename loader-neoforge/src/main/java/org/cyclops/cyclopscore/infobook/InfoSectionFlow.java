package org.cyclops.cyclopscore.infobook;

import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.List;

/**
 * Places the elements of a section on pages in the order they were given.
 * All sizes are measured in text lines.
 *
 * @author rubensworks
 */
public class InfoSectionFlow {

    /**
     * Something that takes up lines on a page.
     *
     * @param lines        The height in lines.
     * @param keepTogether If all lines must be on the same page.
     * @param gapBefore    If an empty line must separate this from the previous item on the same page.
     */
    public record Item(int lines, boolean keepTogether, boolean gapBefore) {
        public static Item text(int lines) {
            return new Item(lines, false, true);
        }

        public static Item block(int lines) {
            return new Item(lines, true, true);
        }

        public static Item row(int lines) {
            return new Item(lines, true, false);
        }
    }

    public record Position(int page, int line) {
    }

    /**
     * The position of each item. Items that are kept together have one position,
     * other items have one position per line.
     */
    public record Result(List<List<Position>> positions, int pages) {
    }

    /**
     * @param items          The items in reading order.
     * @param maxLines       The amount of lines on a page.
     * @param firstPageLines The amount of lines on the first page that are already taken.
     * @return Where each item is placed.
     */
    public static Result paginate(List<Item> items, int maxLines, int firstPageLines) {
        maxLines = Math.max(1, maxLines);
        List<List<Position>> positions = Lists.newArrayListWithCapacity(items.size());
        int page = 0;
        int line = Math.min(firstPageLines, maxLines);
        // The first item on a page never needs a gap.
        boolean pageHasItems = false;
        for (Item item : items) {
            if (item.lines() <= 0) {
                positions.add(Collections.emptyList());
                continue;
            }
            int gap = pageHasItems && item.gapBefore() ? 1 : 0;
            if (item.keepTogether()) {
                if (line + gap + item.lines() > maxLines && (pageHasItems || line > 0)) {
                    page++;
                    line = 0;
                    gap = 0;
                }
                positions.add(List.of(new Position(page, line + gap)));
                line += gap + item.lines();
            } else {
                List<Position> itemPositions = Lists.newArrayListWithCapacity(item.lines());
                // Do not leave a gap at the bottom of a page.
                if (line + gap >= maxLines) {
                    page++;
                    line = 0;
                    gap = 0;
                }
                line += gap;
                int remaining = item.lines();
                while (remaining > 0) {
                    int fit = maxLines - line;
                    if (remaining > fit) {
                        // Avoid a single line of a paragraph at the top or bottom of a page.
                        if (remaining - fit == 1 && fit > 1) {
                            fit--;
                        }
                        if (fit < 2 && line > 0) {
                            fit = 0;
                        }
                    }
                    for (int i = Math.min(fit, remaining); i > 0; i--) {
                        itemPositions.add(new Position(page, line++));
                        remaining--;
                    }
                    if (remaining > 0) {
                        page++;
                        line = 0;
                    }
                }
                positions.add(itemPositions);
            }
            pageHasItems = line > 0;
        }
        return new Result(positions, page + 1);
    }

}
