package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonSet_iterator_4_STest {

    @Test
    public void testIterator() {
        // Create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("singleton-element");

        // Obtain the iterator
        Iterator<String> iterator = set.iterator();
        assertNotNull("Iterator should not be null", iterator);

        // The iterator should have exactly one element
        assertTrue("Iterator should have a next element", iterator.hasNext());
        assertEquals("Iterator should return the correct element",
                "singleton-element", iterator.next());

        // After the single element, hasNext must be false
        assertFalse("Iterator should have no more elements", iterator.hasNext());

        // Calling next() when no elements remain should throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected behavior
        }

        // The iterator should not support remove()
        try {
            iterator.remove();
            fail("Calling remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
