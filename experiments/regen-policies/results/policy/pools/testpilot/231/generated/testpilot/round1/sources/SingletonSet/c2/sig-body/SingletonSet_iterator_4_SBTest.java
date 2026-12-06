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
        String expected = "test-element";
        SingletonSet<String> set = new SingletonSet<>(expected);

        // Act: obtain the iterator
        Iterator<String> it = set.iterator();

        // Assert: iterator should report a next element
        assertTrue("Iterator should have a next element initially", it.hasNext());

        // Assert: next() should return the stored element
        String actual = it.next();
        assertEquals("Iterator should return the stored element", expected, actual);

        // Assert: after consuming the element, hasNext() must be false
        assertFalse("Iterator should have no more elements after next()", it.hasNext());

        // Assert: calling next() again must throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException e) {
            // expected exception
        }
    }
}
