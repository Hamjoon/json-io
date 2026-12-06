package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Collections;
import java.util.ListIterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class EmptyListIteratorFactoryTest {

    private final EmptyListIteratorFactory factory = new EmptyListIteratorFactory();

    /**
     * Verify that {@code newInstance} always returns the same empty ListIterator
     * regardless of the supplied arguments (including nulls).
     */
    @Test
    public void testNewInstanceReturnsEmptyListIterator() {
        // normal call
        ListIterator<?> it1 = (ListIterator<?>) factory.newInstance(String.class, new JsonObject(), null);
        // call with null class and null JsonObject
        ListIterator<?> it2 = (ListIterator<?>) factory.newInstance(null, null, null);

        // both must be the canonical empty iterator from Collections
        assertSame("Both calls should return the same singleton instance",
                Collections.emptyListIterator(), it1);
        assertSame("Both calls should return the same singleton instance", it1, it2);
    }

    /**
     * The iterator must report that it has no elements.
     */
    @Test
    public void testEmptyIteratorState() {
        ListIterator<?> it = (ListIterator<?>) factory.newInstance(Object.class, new JsonObject(), null);
        assertFalse("hasNext() must be false for an empty iterator", it.hasNext());
        assertFalse("hasPrevious() must be false for an empty iterator", it.hasPrevious());
        assertEquals("nextIndex() must be 0 for an empty iterator", 0, it.nextIndex());
        assertEquals("previousIndex() must be -1 for an empty iterator", -1, it.previousIndex());
    }

    /**
     * Calls to {@code next()} and {@code previous()} must throw NoSuchElementException.
     */
    @Test
    public void testEmptyIteratorThrowsOnNextAndPrevious() {
        ListIterator<?> it = (ListIterator<?>) factory.newInstance(Integer.class, new JsonObject(), null);

        // next()
        try {
            it.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // previous()
        try {
            it.previous();
            fail("Calling previous() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    /**
     * The iterator does not support {@code remove()}, {@code set(Object)} or {@code add(Object)}.
     */
    @Test
    public void testEmptyIteratorUnsupportedOperations() {
        ListIterator<Object> it = (ListIterator<Object>) factory.newInstance(Object.class, new JsonObject(), null);

        // remove()
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // set()
        try {
            it.set(new Object());
            fail("set() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // add()
        try {
            it.add(new Object());
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * Ensure that the returned object is indeed a ListIterator and not some other type.
     */
    @Test
    public void testReturnedObjectType() {
        Object result = factory.newInstance(Double.class, new JsonObject(), null);
        assertTrue("Result should be an instance of ListIterator", result instanceof ListIterator);
    }
}
