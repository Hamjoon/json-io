package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonList_iterator_4_STest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonList with a known element
        String expected = "singleton-element";
        SingletonList<String> list = new SingletonList<>(expected);

        // Act: obtain the iterator
        Iterator<String> iterator = list.iterator();

        // Assert: iterator should have the element
        assertTrue("Iterator should have next element", iterator.hasNext());
        assertEquals("Iterator should return the stored element", expected, iterator.next());

        // After the single element, hasNext must be false
        assertFalse("Iterator should be exhausted after one element", iterator.hasNext());

        // next() when exhausted must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() on exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException ignored) {
            // expected
        }

        // remove() is not supported and must throw UnsupportedOperationException
        try {
            iterator.remove();
            fail("Calling remove() on iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
