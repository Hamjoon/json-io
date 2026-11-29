package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SingletonSet_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // ---- Test iterator on a non‑empty SingletonSet ----
        SingletonSet<String> nonEmpty = new SingletonSet<>("payload");
        Iterator<String> it = nonEmpty.iterator();

        // initially hasNext must be true
        assertTrue("Iterator should have a next element initially", it.hasNext());

        // next() should return the stored element
        assertEquals("Iterator should return the stored element", "payload", it.next());

        // after the single element is consumed, hasNext must be false
        assertFalse("Iterator should report no more elements after one call to next()", it.hasNext());

        // calling next() again must throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() after the element is exhausted should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // ---- Test iterator on an empty SingletonSet ----
        SingletonSet<Object> empty = new SingletonSet<>();
        Iterator<Object> emptyIt = empty.iterator();

        // hasNext must be false immediately
        assertFalse("Iterator of an empty SingletonSet should have no next element", emptyIt.hasNext());

        // next() must throw NoSuchElementException without returning anything
        try {
            emptyIt.next();
            fail("Calling next() on an empty SingletonSet iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}
