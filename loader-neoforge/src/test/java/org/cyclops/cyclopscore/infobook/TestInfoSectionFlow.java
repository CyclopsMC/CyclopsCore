package org.cyclops.cyclopscore.infobook;

import org.cyclops.cyclopscore.infobook.InfoSectionFlow.Item;
import org.cyclops.cyclopscore.infobook.InfoSectionFlow.Position;
import org.cyclops.cyclopscore.infobook.InfoSectionFlow.Result;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author rubensworks
 */
public class TestInfoSectionFlow {

    @Test
    public void testEmpty() {
        Result result = InfoSectionFlow.paginate(List.of(), 10, 4);
        assertEquals(1, result.pages());
        assertEquals(List.of(), result.positions());
    }

    @Test
    public void testTextStartsBelowTitle() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(2)), 10, 4);
        assertEquals(1, result.pages());
        assertEquals(List.of(List.of(new Position(0, 4), new Position(0, 5))), result.positions());
    }

    @Test
    public void testGapBetweenParagraphs() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(1), Item.text(1)), 10, 0);
        assertEquals(List.of(List.of(new Position(0, 0)), List.of(new Position(0, 2))), result.positions());
    }

    @Test
    public void testTextSplitsOverPages() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(5)), 3, 0);
        assertEquals(2, result.pages());
        assertEquals(List.of(List.of(new Position(0, 0), new Position(0, 1), new Position(0, 2), new Position(1, 0), new Position(1, 1))), result.positions());
    }

    @Test
    public void testNoSingleLineAtPageStart() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(4)), 3, 0);
        assertEquals(2, result.pages());
        assertEquals(List.of(List.of(new Position(0, 0), new Position(0, 1), new Position(1, 0), new Position(1, 1))), result.positions());
    }

    @Test
    public void testNoSingleLineAtPageEnd() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(3), Item.text(4)), 5, 0);
        assertEquals(2, result.pages());
        assertEquals(List.of(new Position(1, 0), new Position(1, 1), new Position(1, 2), new Position(1, 3)), result.positions().get(1));
    }

    @Test
    public void testShortParagraphMovesAsAWhole() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(2), Item.text(3)), 5, 0);
        assertEquals(2, result.pages());
        assertEquals(List.of(new Position(1, 0), new Position(1, 1), new Position(1, 2)), result.positions().get(1));
    }

    @Test
    public void testSingleLinePages() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(3)), 1, 0);
        assertEquals(3, result.pages());
        assertEquals(List.of(List.of(new Position(0, 0), new Position(1, 0), new Position(2, 0))), result.positions());
    }

    @Test
    public void testNoGapAtPageStart() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(3), Item.text(1)), 3, 0);
        assertEquals(2, result.pages());
        assertEquals(List.of(new Position(1, 0)), result.positions().get(1));
    }

    @Test
    public void testNoGapAtPageEnd() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(2), Item.text(1)), 3, 0);
        assertEquals(2, result.pages());
        assertEquals(List.of(new Position(1, 0)), result.positions().get(1));
    }

    @Test
    public void testBlockFollowsItsParagraph() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(2), Item.block(3), Item.text(1)), 10, 0);
        assertEquals(1, result.pages());
        assertEquals(List.of(new Position(0, 3)), result.positions().get(1));
        assertEquals(List.of(new Position(0, 7)), result.positions().get(2));
    }

    @Test
    public void testBlockMovesToNextPageWhenItDoesNotFit() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(2), Item.block(8)), 10, 0);
        assertEquals(2, result.pages());
        assertEquals(List.of(new Position(1, 0)), result.positions().get(1));
    }

    @Test
    public void testBlockFitsExactly() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(2), Item.block(7)), 10, 0);
        assertEquals(1, result.pages());
        assertEquals(List.of(new Position(0, 3)), result.positions().get(1));
    }

    @Test
    public void testOversizedBlockStaysOnEmptyPage() {
        Result result = InfoSectionFlow.paginate(List.of(Item.block(20)), 10, 0);
        assertEquals(1, result.pages());
        assertEquals(List.of(new Position(0, 0)), result.positions().get(0));
    }

    @Test
    public void testOversizedBlockLeavesTitlePage() {
        Result result = InfoSectionFlow.paginate(List.of(Item.block(8)), 10, 4);
        assertEquals(2, result.pages());
        assertEquals(List.of(new Position(1, 0)), result.positions().get(0));
    }

    @Test
    public void testRowsHaveNoGaps() {
        Result result = InfoSectionFlow.paginate(List.of(Item.row(1), Item.row(2), Item.row(1)), 3, 0);
        assertEquals(2, result.pages());
        assertEquals(List.of(new Position(0, 0)), result.positions().get(0));
        assertEquals(List.of(new Position(0, 1)), result.positions().get(1));
        assertEquals(List.of(new Position(1, 0)), result.positions().get(2));
    }

    @Test
    public void testEmptyItemTakesNoSpace() {
        Result result = InfoSectionFlow.paginate(List.of(Item.text(1), Item.text(0), Item.text(1)), 10, 0);
        assertEquals(List.of(), result.positions().get(1));
        assertEquals(List.of(new Position(0, 2)), result.positions().get(2));
    }

}
