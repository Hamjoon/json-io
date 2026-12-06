package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonSet_iterator_4_STest {

    @Test
    public void testIterator() {
        // Create a SingletonSet with a known element
        SingletonSet<String> set = new SingletonSet<>("test-element");

        // Obtain an iterator and verify its behavior
        Iterator<String> iterator = set.iterator();
        assertNotNull("Iterator should not be null", iterator);

        // The iterator should have exactly one element
        assertTrue("Iterator should have a next element", iterator.hasNext());
        assertEquals("Iterator should return the stored element", "test-element", iterator.next());

        // After the single element, hasNext must be false
        assertFalse("Iterator should have no more elements", iterator.hasNext());

        // Calling next() when no elements remain should throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected exception
        }

        // The iterator should not support remove()
        try {
            iterator.remove();
            fail("Calling remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Verify that a fresh iterator behaves the same way
        Iterator<String> secondIterator = set.iterator();
        assertTrue(secondIterator.hasNext());
        assertEquals("test-element", secondIterator.next());
        assertFalse(secondIterator.hasNext());
    }
}
