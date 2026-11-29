package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Tests the iterator returned by {@link SingletonSet#iterator()}.
 */
public class SingletonSet_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonSet containing a known element.
        SingletonSet<String> set = new SingletonSet<>("test-element");

        // Act: obtain the iterator.
        Iterator<String> it = set.iterator();

        // Assert: the iterator should report that it has a next element.
        assertTrue("Iterator should have a next element initially", it.hasNext());

        // The first call to next() must return the stored element.
        String value = it.next();
        assertEquals("Iterator should return the stored element", "test-element", value);

        // After the element has been consumed, hasNext() must be false.
        assertFalse("Iterator should have no more elements after one retrieval", it.hasNext());

        // Subsequent calls to next() must throw NoSuchElementException.
        try {
            it.next();
            fail("Calling next() after the element is exhausted should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}
