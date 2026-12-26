package org.cyclops.cyclopscore.infobook;

import org.cyclops.cyclopscore.infobook.InfoBookBreadcrumbs.Layout;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author rubensworks
 */
public class TestInfoBookBreadcrumbs {

    // Home > Manual > Parts > Readers > Redstone
    private static final int[] DEEP = {24, 35, 28, 42, 48};
    private static final int SEPARATOR = 14;
    private static final int ELLIPSIS = 6;

    @Test
    public void testEverythingFits() {
        assertEquals(new Layout(true, 0, true), InfoBookBreadcrumbs.fit(DEEP, SEPARATOR, ELLIPSIS, 46, 300));
    }

    @Test
    public void testWidth() {
        assertEquals(24 + 35 + 28 + 42 + 48 + 4 * 14, InfoBookBreadcrumbs.getWidth(DEEP, SEPARATOR, ELLIPSIS, new Layout(true, 0, true)));
        assertEquals(24 + 35 + 28 + 42 + 3 * 14, InfoBookBreadcrumbs.getWidth(DEEP, SEPARATOR, ELLIPSIS, new Layout(false, 0, true)));
        assertEquals(24 + 6 + 42 + 2 * 14, InfoBookBreadcrumbs.getWidth(DEEP, SEPARATOR, ELLIPSIS, new Layout(false, 2, true)));
        assertEquals(24, InfoBookBreadcrumbs.getWidth(new int[]{24}, SEPARATOR, ELLIPSIS, new Layout(true, 0, true)));
        assertEquals(24, InfoBookBreadcrumbs.getWidth(new int[]{24, 44}, SEPARATOR, ELLIPSIS, new Layout(false, 0, true)));
    }

    @Test
    public void testCurrentIsLeftOutFirst() {
        assertEquals(new Layout(false, 0, true), InfoBookBreadcrumbs.fit(DEEP, SEPARATOR, ELLIPSIS, 46, 185 + 46));
    }

    @Test
    public void testMiddleIsLeftOutBeforeRootAndParent() {
        assertEquals(new Layout(false, 1, true), InfoBookBreadcrumbs.fit(DEEP, SEPARATOR, ELLIPSIS, 46, 170 + 46));
        Layout layout = InfoBookBreadcrumbs.fit(DEEP, SEPARATOR, ELLIPSIS, 46, 114 + 46);
        assertEquals(new Layout(false, 2, true), layout);
        assertTrue(InfoBookBreadcrumbs.isShown(0, DEEP.length, layout));
        assertFalse(InfoBookBreadcrumbs.isShown(1, DEEP.length, layout));
        assertFalse(InfoBookBreadcrumbs.isShown(2, DEEP.length, layout));
        assertTrue(InfoBookBreadcrumbs.isShown(3, DEEP.length, layout));
        assertFalse(InfoBookBreadcrumbs.isShown(4, DEEP.length, layout));
    }

    @Test
    public void testIndexIsLeftOutLast() {
        assertEquals(new Layout(false, 2, false), InfoBookBreadcrumbs.fit(DEEP, SEPARATOR, ELLIPSIS, 46, 126));
    }

    @Test
    public void testWithoutIndexMoreOfThePathIsShown() {
        // Home > Tutorials > Menril Basics
        assertEquals(new Layout(false, 0, false), InfoBookBreadcrumbs.fit(new int[]{24, 44, 70}, SEPARATOR, ELLIPSIS, 46, 126));
    }

    @Test
    public void testRootAndParentAreNeverLeftOut() {
        assertEquals(new Layout(false, 2, false), InfoBookBreadcrumbs.fit(DEEP, SEPARATOR, ELLIPSIS, 46, 10));
        assertEquals(new Layout(false, 0, true), InfoBookBreadcrumbs.fit(new int[]{24, 44}, SEPARATOR, ELLIPSIS, 0, 10));
    }

    @Test
    public void testRootOnly() {
        assertEquals(new Layout(true, 0, true), InfoBookBreadcrumbs.fit(new int[]{24}, SEPARATOR, ELLIPSIS, 0, 10));
    }

}
