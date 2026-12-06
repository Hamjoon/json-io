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
        String element = "singleton";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Act: obtain an iterator
        Iterator<String> iterator = set.iterator();

        // Assert: iterator should not be null
        assertNotNull("Iterator should not be null", iterator);

        // First call to hasNext() must be true
        assertTrue("Iterator should have a next element", iterator.hasNext());

        // next() must return the stored element
        assertEquals("Iterator should return the stored element", element, iterator.next());

        // After the single element is consumed, hasNext() must be false
        assertFalse("Iterator should have no more elements", iterator.hasNext());

        // Calling next() again must throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() after exhaustion should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // remove() is not supported and must throw UnsupportedOperationException
        try {
            iterator.remove();
            fail("Calling remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // A fresh iterator must start over and see the element again
        Iterator<String> freshIterator = set.iterator();
        assertTrue("Fresh iterator should have a next element", freshIterator.hasNext());
        assertEquals("Fresh iterator should return the stored element", element, freshIterator.next());
        assertFalse("Fresh iterator should be exhausted after one element", freshIterator.hasNext());
    }
}
