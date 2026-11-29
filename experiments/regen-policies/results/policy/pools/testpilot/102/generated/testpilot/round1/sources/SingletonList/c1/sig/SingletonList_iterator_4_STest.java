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
        Iterator<String> iterator = list.iterator();

        // Assert: iterator should have exactly one element
        assertNotNull("Iterator should not be null", iterator);
        assertTrue("Iterator should have a next element", iterator.hasNext());
        assertEquals("Iterator should return the stored element", element, iterator.next());
        assertFalse("Iterator should have no more elements after one retrieval", iterator.hasNext());

        // Assert: calling next() when no elements remain should throw NoSuchElementException
        try {
            iterator.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected exception
        }

        // Assert: remove() is not supported and should throw UnsupportedOperationException
        try {
            iterator.remove();
            fail("Expected UnsupportedOperationException when calling remove() on iterator");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
