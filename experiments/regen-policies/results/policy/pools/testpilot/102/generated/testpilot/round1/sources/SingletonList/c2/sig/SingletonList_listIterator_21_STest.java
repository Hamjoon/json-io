package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.UnsupportedOperationException;

public class SingletonList_listIterator_21_STest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("hello");

        // Obtain the ListIterator
        ListIterator<String> it = list.listIterator();

        // Initial state
        assertTrue("Iterator should have next element initially", it.hasNext());
        assertFalse("Iterator should not have previous element initially", it.hasPrevious());
        assertEquals("Initial nextIndex should be 0", 0, it.nextIndex());
        assertEquals("Initial previousIndex should be -1", -1, it.previousIndex());

        // Retrieve the element
        String next = it.next();
        assertEquals("Element returned by next() should match", "hello", next);

        // State after consuming the only element
        assertFalse("Iterator should not have next after consuming the element", it.hasNext());
        assertTrue("Iterator should have previous after consuming the element", it.hasPrevious());
        assertEquals("nextIndex after consuming should be 1", 1, it.nextIndex());
        assertEquals("previousIndex after consuming should be 0", 0, it.previousIndex());

        // Retrieve the element via previous()
        String prev = it.previous();
        assertEquals("Element returned by previous() should match", "hello", prev);

        // Verify that calling next() again works (moves forward again)
        assertTrue("Iterator should have next after moving back", it.hasNext());
        assertEquals("next() after previous() should return the element again", "hello", it.next());

        // Verify that calling next() now throws NoSuchElementException
        try {
            it.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Verify that remove() is unsupported
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that set() is unsupported
        try {
            it.set("world");
            fail("set() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that add() is unsupported
        try {
            it.add("world");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
