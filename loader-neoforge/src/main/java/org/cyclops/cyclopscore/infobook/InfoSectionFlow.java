package org.cyclops.cyclopscore.infobook;

import com.google.common.collect.Lists;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Places the elements of a section on pages in the order they were given.
 * All sizes are measured in text lines.
 *
 * @author rubensworks
 */
public class InfoSectionFlow {

    // A paragraph is only split to fill the room that a moved block left if at least this many lines fit there
    private static final int MIN_FILL_LINES = 4;

    public enum Type {
        /**
         * Lines that can be divided over pages. An empty line separates two paragraphs.
         */
        TEXT,
        /**
         * Stays on one page and has its own padding. If it does not fit on a page,
         * it moves to the top of the next page and the text after it fills the page.
         */
        BLOCK,
        /**
         * Stays on one page, directly below the previous item.
         */
        ROW
    }

    /**
     * Something that takes up lines on a page.
     *
     * @param lines The height in lines.
     * @param type  How the item is placed.
     */
    public record Item(int lines, Type type) {
        public static Item text(int lines) {
            return new Item(lines, Type.TEXT);
        }

        public static Item block(int lines) {
            return new Item(lines, Type.BLOCK);
        }

        public static Item row(int lines) {
            return new Item(lines, Type.ROW);
        }
    }

    public record Position(int page, int line) {
    }

    /**
     * The position of each item. Text has one position per line, other items have one position.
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
        return new Paginator(items, Math.max(1, maxLines), firstPageLines).paginate();
    }

    private static class Paginator {
        private final List<Item> items;
        private final int maxLines;
        private final List<List<Position>> positions;
        // Blocks that did not fit on the page they belong to
        private final Deque<Integer> floating = new ArrayDeque<>();
        private int page = 0;
        private int line;
        // The item above the current line, or null at the top of a page
        @Nullable
        private Type previous = null;

        private Paginator(List<Item> items, int maxLines, int firstPageLines) {
            this.items = items;
            this.maxLines = maxLines;
            this.line = Math.min(firstPageLines, maxLines);
            this.positions = Lists.newArrayList(Collections.nCopies(items.size(), Collections.emptyList()));
        }

        private Result paginate() {
            for (int i = 0; i < items.size(); i++) {
                Item item = items.get(i);
                if (item.lines() <= 0) {
                    continue;
                }
                switch (item.type()) {
                    case TEXT -> placeText(i);
                    case BLOCK -> {
                        // Blocks stay in order
                        if (!floating.isEmpty() || !placeTogether(i)) {
                            floating.add(i);
                        }
                    }
                    case ROW -> {
                        while (!placeTogether(i)) {
                            nextPage();
                        }
                    }
                }
            }
            while (!floating.isEmpty()) {
                nextPage();
            }
            return new Result(positions, page + 1);
        }

        private int getGap(Type type) {
            return previous == null || previous == Type.BLOCK || type == Type.ROW ? 0 : 1;
        }

        private void nextPage() {
            page++;
            line = 0;
            previous = null;
            while (!floating.isEmpty() && placeTogether(floating.peek())) {
                floating.poll();
            }
        }

        private boolean placeTogether(int index) {
            Item item = items.get(index);
            int gap = getGap(item.type());
            // An item that is higher than a page is placed at the top of one anyway
            if (line + gap + item.lines() > maxLines && line > 0) {
                return false;
            }
            positions.set(index, List.of(new Position(page, line + gap)));
            line += gap + item.lines();
            previous = item.type();
            return true;
        }

        private void placeText(int index) {
            int remaining = items.get(index).lines();
            List<Position> itemPositions = Lists.newArrayListWithCapacity(remaining);
            int available = maxLines - line - getGap(Type.TEXT);
            // Do not leave a gap at the bottom of a page.
            if (available <= 0 || (!floating.isEmpty() && remaining > available && available < MIN_FILL_LINES)) {
                nextPage();
            }
            line += getGap(Type.TEXT);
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
                    nextPage();
                }
            }
            previous = Type.TEXT;
            positions.set(index, itemPositions);
        }
    }

}
