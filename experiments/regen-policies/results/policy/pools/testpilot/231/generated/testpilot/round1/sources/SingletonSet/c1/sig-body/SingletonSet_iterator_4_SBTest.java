package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonSet_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonSet containing a known element
        String expected = "testElement";
        SingletonSet<String> set = new SingletonSet<>(expected);

        // Act: obtain the iterator
        Iterator<String> iterator = set.iterator();

        // Assert: iterator reports a next element initially
        assertTrue("Iterator should have a next element before consumption", iterator.hasNext());

        // Assert: next() returns the expected element
        assertEquals("Iterator should return the stored element", expected, iterator.next());

        // Assert: after the single element is consumed, hasNext() is false
        assertFalse("Iterator should have no further elements after the single element is consumed", iterator.hasNext());

        // Assert: calling next() again throws NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on an exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expectedException) {
            // Expected path – test passes
        }
    }
}
