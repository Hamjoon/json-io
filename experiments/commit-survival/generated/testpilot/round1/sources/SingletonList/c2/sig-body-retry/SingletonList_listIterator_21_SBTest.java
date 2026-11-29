package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class SingletonList_listIterator_21_SBTest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("foo");

        // Obtain a ListIterator positioned at the start (index 0)
        ListIterator<String> it = list.listIterator();

        // Initial state checks
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // Retrieve the element via next()
        assertEquals("foo", it.next());

        // State after moving forward once
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());

        // Move back via previous()
        assertEquals("foo", it.previous());

        // State after moving back to the start
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());

        // Verify that mutation operations are unsupported
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The SingletonList iterator throws IllegalStateException for set()
        try {
            it.set("bar");
            fail("Expected IllegalStateException from set()");
        } catch (IllegalStateException expected) {
            // expected
        }

        try {
            it.add("baz");
            fail("Expected UnsupportedOperationException from add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that listIterator(1) positions the iterator after the element
        ListIterator<String> itAfter = list.listIterator(1);
        assertEquals(1, itAfter.nextIndex());
        assertEquals(0, itAfter.previousIndex());
        assertFalse(itAfter.hasNext());
        assertTrue(itAfter.hasPrevious());
        assertEquals("foo", itAfter.previous());
    }
}
