package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class SingletonList_listIterator_22_STest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("foo");

        // ----- iterator starting at index 0 -----
        ListIterator<String> it0 = list.listIterator(0);
        // initial state
        assertTrue(it0.hasNext());
        assertFalse(it0.hasPrevious());
        assertEquals(0, it0.nextIndex());
        assertEquals(-1, it0.previousIndex());

        // iterate forward
        assertEquals("foo", it0.next());
        assertFalse(it0.hasNext());
        assertTrue(it0.hasPrevious());
        assertEquals(1, it0.nextIndex());
        assertEquals(0, it0.previousIndex());

        // iterate backward
        assertEquals("foo", it0.previous());
        assertTrue(it0.hasNext());
        assertFalse(it0.hasPrevious());
        assertEquals(0, it0.nextIndex());
        assertEquals(-1, it0.previousIndex());

        // unsupported operations
        try {
            it0.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}

        // set() on a SingletonList iterator throws IllegalStateException
        // because the iterator does not support element replacement.
        try {
            it0.set("bar");
            fail("set() should throw IllegalStateException");
        } catch (IllegalStateException ignored) {}

        try {
            it0.add("bar");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}

        // ----- iterator starting at index 1 (end of list) -----
        ListIterator<String> it1 = list.listIterator(1);
        assertFalse(it1.hasNext());
        assertTrue(it1.hasPrevious());
        assertEquals(1, it1.nextIndex());
        assertEquals(0, it1.previousIndex());

        // previous element from end
        assertEquals("foo", it1.previous());
        assertTrue(it1.hasNext());
        assertFalse(it1.hasPrevious());
        assertEquals(0, it1.nextIndex());
        assertEquals(-1, it1.previousIndex());

        // ----- invalid index should throw IndexOutOfBoundsException -----
        try {
            list.listIterator(2);
            fail("listIterator(2) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {}
    }
}
