package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class SingletonList_listIterator_22_STest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // ----- Test iterator at index 0 (start of the list) -----
        ListIterator<String> it0 = list.listIterator(0);
        // initial cursor position
        assertEquals(0, it0.nextIndex());
        assertEquals(-1, it0.previousIndex());
        assertTrue(it0.hasNext());
        assertFalse(it0.hasPrevious());

        // iterate forward
        assertEquals("element", it0.next());
        assertEquals(1, it0.nextIndex());
        assertEquals(0, it0.previousIndex());
        assertFalse(it0.hasNext());
        assertTrue(it0.hasPrevious());

        // iterate backward
        assertEquals("element", it0.previous());
        assertEquals(0, it0.nextIndex());
        assertEquals(-1, it0.previousIndex());
        assertTrue(it0.hasNext());
        assertFalse(it0.hasPrevious());

        // verify unsupported operations
        try {
            it0.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The SingletonList iterator throws IllegalStateException for set()
        try {
            it0.set("new");
            fail("set() should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected
        }

        try {
            it0.add("new");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- Test iterator at index 1 (end of the list) -----
        ListIterator<String> it1 = list.listIterator(1);
        assertEquals(1, it1.nextIndex());
        assertEquals(0, it1.previousIndex());
        assertFalse(it1.hasNext());
        assertTrue(it1.hasPrevious());

        // moving backward should return the element
        assertEquals("element", it1.previous());
        assertEquals(0, it1.nextIndex());
        assertEquals(-1, it1.previousIndex());

        // ----- Test illegal index values -----
        try {
            list.listIterator(-1);
            fail("listIterator(-1) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            list.listIterator(2);
            fail("listIterator(2) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
