package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SingletonList#iterator()}.
 */
public class SingletonList_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonList containing a single known element.
        String expected = "singleton-element";
        SingletonList<String> list = new SingletonList<>(expected);

        // Act: obtain the iterator.
        Iterator<String> iterator = list.iterator();

        // Assert: iterator should report that an element is available.
        assertTrue("Iterator should have a next element", iterator.hasNext());

        // The first (and only) call to next() must return the stored element.
        assertEquals("Iterator returned unexpected element", expected, iterator.next());

        // After the single element is consumed, hasNext() must be false.
        assertFalse("Iterator should have no more elements", iterator.hasNext());

        // Calling next() again must throw NoSuchElementException.
        try {
            iterator.next();
            fail("Calling next() after exhaustion should throw NoSuchElementException");
        } catch (NoSuchElementException expectedException) {
            // Expected path.
        }

        // The iterator returned by SingletonList is immutable; remove() must throw
        // UnsupportedOperationException.
        try {
            iterator.remove();
            fail("Calling remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expectedException) {
            // Expected path.
        }
    }
}
