package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.UnsupportedOperationException;

public class SingletonSet_iterator_4_STest {

    @Test
    public void testIterator() {
        // Create a SingletonSet with a known element
        String element = "singleton";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Obtain the iterator
        Iterator<String> it = set.iterator();

        // The iterator should have exactly one element
        assertTrue("Iterator should have a next element", it.hasNext());
        assertEquals("Iterator should return the stored element", element, it.next());
        assertFalse("Iterator should be exhausted after one element", it.hasNext());

        // Calling next() again must throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() on exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // The iterator's remove operation should be unsupported
        it = set.iterator(); // get a fresh iterator
        it.next(); // move to the element
        try {
            it.remove();
            fail("Calling remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
