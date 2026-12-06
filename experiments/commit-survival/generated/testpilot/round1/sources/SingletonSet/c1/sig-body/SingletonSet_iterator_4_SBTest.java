package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonSet_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Create a SingletonSet with a known element
        SingletonSet<String> set = new SingletonSet<>("test-element");

        // Obtain the iterator
        Iterator<String> iterator = set.iterator();

        // The iterator should report that it has a next element
        assertTrue("Iterator should have next before first call to next()", iterator.hasNext());

        // The first call to next() should return the stored element
        assertEquals("Iterator should return the stored element", "test-element", iterator.next());

        // After the element has been consumed, hasNext() must be false
        assertFalse("Iterator should have no more elements after one call to next()", iterator.hasNext());

        // Subsequent call to next() must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // Expected exception
        }

        // A fresh iterator must behave the same way (independent of previous iterator)
        Iterator<String> freshIterator = set.iterator();
        assertTrue("Fresh iterator should have next", freshIterator.hasNext());
        assertEquals("Fresh iterator should return the same element", "test-element", freshIterator.next());
        assertFalse("Fresh iterator should be exhausted after one element", freshIterator.hasNext());
    }
}
