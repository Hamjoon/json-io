package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonList_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonList with a single element
        String expected = "singleElement";
        SingletonList<String> list = new SingletonList<>(expected);

        // Act: obtain the iterator
        Iterator<String> iterator = list.iterator();

        // Assert: iterator should report one element
        assertTrue("Iterator should have next element", iterator.hasNext());
        assertEquals("Iterator should return the stored element", expected, iterator.next());

        // After the single element, hasNext must be false
        assertFalse("Iterator should have no more elements", iterator.hasNext());

        // next() now must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException ignored) {
            // expected
        }

        // remove() is not supported and should throw UnsupportedOperationException
        try {
            iterator.remove();
            fail("Calling remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
