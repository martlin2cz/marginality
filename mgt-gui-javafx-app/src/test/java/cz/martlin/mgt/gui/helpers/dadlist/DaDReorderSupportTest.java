package cz.martlin.mgt.gui.helpers.dadlist;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cz.martlin.mgt.gui.helpers.dadlist.DaDReorderSupport;
import org.junit.jupiter.api.Test;

/**
 * Tests the pure drop-index computation {@link DaDReorderSupport#computeInsertIndex}, the only
 * piece of the drag-and-drop logic that doesn't require a live {@code Scene}/{@code Stage}.
 */
class DaDReorderSupportTest {

    @Test
    void testDragDown() {
        int expectedIndex = 2;
        int actualIndex = DaDReorderSupport.computeInsertIndex(0, 2, false);
        assertEquals(expectedIndex, actualIndex);
    }

    @Test
    void testDragUp() {
        int expectedIndex = 1;
        int actualIndex = DaDReorderSupport.computeInsertIndex(3, 1, true);
        assertEquals(expectedIndex, actualIndex);
    }

    @Test
    void testDragToSameIndexIsNoOp() {
        int expectedIndex = 2;
        int actualIndex = DaDReorderSupport.computeInsertIndex(2, 2, true);
        assertEquals(expectedIndex, actualIndex);
    }

    @Test
    void testDropAboveFirstRow() {
        int expectedIndex = 0;
        int actualIndex = DaDReorderSupport.computeInsertIndex(3, 0, true);
        assertEquals(expectedIndex, actualIndex);
    }

    @Test
    void testDropBelowLastRow() {
        int expectedIndex = 4;
        int actualIndex = DaDReorderSupport.computeInsertIndex(0, 4, false);
        assertEquals(expectedIndex, actualIndex);
    }

    @Test
    void testDropIntoEmptyTrailingCell() {
        int itemsSize = 5;
        int expectedIndex = 4;
        int actualIndex = DaDReorderSupport.computeInsertIndex(1, itemsSize, true);
        assertEquals(expectedIndex, actualIndex);
    }

}
