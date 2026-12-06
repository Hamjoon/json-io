package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonList_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonList with a known element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain the iterator
        Iterator<String> iterator = list.iterator();

        // Assert: iterator should not be null
        assertNotNull("Iterator should not be null", iterator);

        // First call to hasNext() must be true
        assertTrue("Iterator should have a next element initially", iterator.hasNext());

        // next() must return the element we supplied
        assertEquals("Iterator should return the singleton element", element, iterator.next());

        // After consuming the only element, hasNext() must be false
        assertFalse("Iterator should have no more elements after one next()", iterator.hasNext());

        // Calling next() again must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
