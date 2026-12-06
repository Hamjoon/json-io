package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class SingletonList_listIterator_22_STest {

    @Test
    public void testListIterator() {
        // Create a singleton list with a known element.
        SingletonList<String> list = new SingletonList<>("alpha");

        // ---------- index 0 (iterator positioned before the element) ----------
        ListIterator<String> it = list.listIterator(0);
        // initial cursor state
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // move forward
        assertEquals("alpha", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // move backward
        assertEquals("alpha", it.previous());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // ---------- index 1 (iterator positioned after the element) ----------
        ListIterator<String> it1 = list.listIterator(1);
        assertEquals(1, it1.nextIndex());
        assertEquals(0, it1.previousIndex());
        assertFalse(it1.hasNext());
        assertTrue(it1.hasPrevious());

        // move backward from the end
        assertEquals("alpha", it1.previous());
        assertEquals(0, it1.nextIndex());
        assertEquals(-1, it1.previousIndex());

        // ---------- invalid indices ----------
        try {
            list.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.listIterator(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // ---------- unsupported modification operations ----------
        ListIterator<String> it2 = list.listIterator(0);
        // remove() should be unsupported
        try {
            it2.remove();
            fail("Expected UnsupportedOperationException on remove()");
        } catch (UnsupportedOperationException ignored) {
        }

        // set() requires a preceding next()/previous(); we move first,
        // then verify that set is still unsupported.
        it2.next(); // position the iterator after the element
        try {
            it2.set("beta");
            fail("Expected UnsupportedOperationException on set()");
        } catch (UnsupportedOperationException ignored) {
        }

        // add() should be unsupported regardless of position
        try {
            it2.add("beta");
            fail("Expected UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
