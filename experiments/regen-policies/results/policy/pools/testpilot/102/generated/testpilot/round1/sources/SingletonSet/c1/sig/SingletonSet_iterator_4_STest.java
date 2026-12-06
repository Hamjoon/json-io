package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonSet_iterator_4_STest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonSet with a known element
        String element = "singleton-element";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Act: obtain the iterator
        Iterator<String> it = set.iterator();

        // Assert: iterator is not null
        assertNotNull("Iterator should not be null", it);

        // Assert: hasNext should be true before the first element
        assertTrue("Iterator should have next before first call", it.hasNext());

        // Assert: next should return the stored element
        assertEquals("Iterator should return the singleton element", element, it.next());

        // Assert: after consuming the element, hasNext should be false
        assertFalse("Iterator should have no more elements after one call", it.hasNext());

        // Assert: calling next again should throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // Assert: remove operation is not supported and should throw UnsupportedOperationException
        try {
            it.remove();
            fail("Calling remove() on SingletonSet iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
