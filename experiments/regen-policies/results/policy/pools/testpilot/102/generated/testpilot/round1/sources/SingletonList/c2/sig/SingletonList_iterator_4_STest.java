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
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain the iterator
        Iterator<String> it = list.iterator();

        // Assert: iterator should not be null
        assertNotNull("Iterator should not be null", it);

        // First call to hasNext() must be true
        assertTrue("Iterator should have next element initially", it.hasNext());

        // next() must return the stored element
        assertEquals("Iterator should return the stored element", element, it.next());

        // After consuming the element, hasNext() must be false
        assertFalse("Iterator should have no more elements after one next()", it.hasNext());

        // Calling next() again must throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected exception
        }

        // remove() is not supported and should throw UnsupportedOperationException
        try {
            it.remove();
            fail("Calling remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
