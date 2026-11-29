package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonSet_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("test-element");

        // Obtain the iterator
        Iterator<String> it = set.iterator();

        // The iterator should report that it has a next element
        assertTrue("Iterator should have next before first call to next()", it.hasNext());

        // The next element should be the one we inserted
        String element = it.next();
        assertEquals("Iterator should return the stored element", "test-element", element);

        // After the element has been consumed, hasNext must be false
        assertFalse("Iterator should have no more elements after one retrieval", it.hasNext());

        // Subsequent call to next() must throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
