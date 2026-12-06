package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonSet_iterator_4_STest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonSet containing a single element
        String element = "singleElement";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Act: obtain the iterator
        Iterator<String> iterator = set.iterator();

        // Assert: iterator should have the element, then be exhausted
        assertTrue("Iterator should have a next element", iterator.hasNext());
        assertEquals("Iterator should return the stored element", element, iterator.next());
        assertFalse("Iterator should be exhausted after one element", iterator.hasNext());

        // Assert: calling next() when exhausted should throw NoSuchElementException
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
