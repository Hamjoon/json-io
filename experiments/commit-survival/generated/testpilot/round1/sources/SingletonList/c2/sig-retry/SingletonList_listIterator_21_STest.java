package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class SingletonList_listIterator_21_STest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("hello");

        // Obtain the ListIterator
        ListIterator<String> it = list.listIterator();

        // Initial state
        assertTrue("Iterator should have a next element initially", it.hasNext());
        assertFalse("Iterator should not have a previous element initially", it.hasPrevious());
        assertEquals("Initial nextIndex should be 0", 0, it.nextIndex());
        assertEquals("Initial previousIndex should be -1", -1, it.previousIndex());

        // Move forward
        String next = it.next();
        assertEquals("The element returned by next() should be the stored value", "hello", next);
        assertFalse("After consuming the only element, hasNext() should be false", it.hasNext());
        assertTrue("After consuming the only element, hasPrevious() should be true", it.hasPrevious());
        assertEquals("After next(), nextIndex should be 1", 1, it.nextIndex());
        assertEquals("After next(), previousIndex should be 0", 0, it.previousIndex());

        // Move backward
        String prev = it.previous();
        assertEquals("The element returned by previous() should be the stored value", "hello", prev);
        assertTrue("After moving back, hasNext() should be true again", it.hasNext());
        assertFalse("After moving back, hasPrevious() should be false again", it.hasPrevious());
        assertEquals("After previous(), nextIndex should be 0", 0, it.nextIndex());
        assertEquals("After previous(), previousIndex should be -1", -1, it.previousIndex());

        // Verify that mutation operations are unsupported / illegal
        try {
            it.remove();
            fail("remove() should throw IllegalStateException or UnsupportedOperationException");
        } catch (IllegalStateException | UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("world");
            fail("set() should throw IllegalStateException or UnsupportedOperationException");
        } catch (IllegalStateException | UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("world");
            fail("add() should throw IllegalStateException or UnsupportedOperationException");
        } catch (IllegalStateException | UnsupportedOperationException expected) {
            // expected
        }
    }
}
