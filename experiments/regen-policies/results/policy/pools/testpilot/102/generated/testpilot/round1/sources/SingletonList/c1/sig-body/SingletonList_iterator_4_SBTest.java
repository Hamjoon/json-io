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
        String expected = "singleton-element";
        SingletonList<String> list = new SingletonList<>(expected);

        // Act: obtain an iterator from the list
        Iterator<String> iterator = list.iterator();

        // Assert: iterator is not null and behaves as a single‑element iterator
        assertNotNull("Iterator should not be null", iterator);
        assertTrue("Iterator should have a next element", iterator.hasNext());

        // The first (and only) element returned must be the one we supplied
        assertEquals("Iterator should return the correct element", expected, iterator.next());

        // After the single element, hasNext must be false
        assertFalse("Iterator should have no more elements", iterator.hasNext());

        // Calling next() again must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException ignored) {
            // Expected exception
        }

        // A fresh iterator should also support remove() throwing UnsupportedOperationException
        Iterator<String> removable = list.iterator();
        assertTrue(removable.hasNext());
        removable.next(); // move to the element
        try {
            removable.remove();
            fail("remove() should throw UnsupportedOperationException for SingletonList");
        } catch (UnsupportedOperationException ignored) {
            // Expected exception
        }
    }
}
