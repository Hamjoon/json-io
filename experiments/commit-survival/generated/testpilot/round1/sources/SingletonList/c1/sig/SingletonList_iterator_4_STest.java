package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SingletonList_iterator_4_STest {

    @Test
    public void testIterator() {
        // Arrange: create a SingletonList with a known element
        String element = "singleton-element";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain the iterator
        Iterator<String> it = list.iterator();

        // Assert: iterator should have exactly one element
        assertTrue("Iterator should have a next element initially", it.hasNext());

        // The first call to next() must return the stored element
        String retrieved = it.next();
        assertEquals("Iterator should return the stored element", element, retrieved);

        // After the single element is consumed, hasNext() must be false
        assertFalse("Iterator should have no more elements after one retrieval", it.hasNext());

        // Calling next() again must throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // The iterator should not support remove()
        try {
            it.remove();
            fail("Calling remove() on the iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
