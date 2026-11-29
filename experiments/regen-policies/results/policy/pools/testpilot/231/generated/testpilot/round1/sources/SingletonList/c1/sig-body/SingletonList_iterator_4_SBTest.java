package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.Iterator;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class SingletonList_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonList with a known element
        String element = "singleton-element";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain an iterator
        Iterator<String> iterator = list.iterator();

        // Assert: iterator should have the element
        assertTrue("Iterator should have next element", iterator.hasNext());
        assertEquals("Iterator should return the stored element", element, iterator.next());

        // After the single element, hasNext must be false
        assertFalse("Iterator should have no more elements", iterator.hasNext());

        // Calling next() again must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected behavior
        }

        // The iterator should not support remove()
        iterator = list.iterator();
        iterator.next(); // move to the element
        try {
            iterator.remove();
            fail("Calling remove() on SingletonList iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
