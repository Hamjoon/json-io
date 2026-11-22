package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyIteratorFactoryTest {

    private final EmptyIteratorFactory factory = new EmptyIteratorFactory();

    /**
     * Verify that {@code newInstance} returns the standard empty iterator
     * and that the iterator behaves as expected (has no elements).
     */
    @Test
    public void testNewInstanceReturnsEmptyIterator() {
        Iterator<?> it = (Iterator<?>) factory.newInstance(Object.class, new JsonObject(), null);
        assertNotNull("Iterator must not be null", it);
        assertFalse("Iterator should have no elements", it.hasNext());
        // The iterator returned by Collections.emptyIterator() is a singleton.
        assertSame("Should be the same singleton instance as Collections.emptyIterator()",
                Collections.emptyIterator(), it);
    }

    /**
     * The factory should ignore its arguments; passing {@code null} for any
     * of them must still produce a valid empty iterator.
     */
    @Test
    public void testNewInstanceIgnoresNullParameters() {
        // all nulls
        Iterator<?> itAllNull = (Iterator<?>) factory.newInstance(null, null, null);
        assertNotNull(itAllNull);
        assertFalse(itAllNull.hasNext());

        // null class, non‑null JsonObject
        Iterator<?> itNullClass = (Iterator<?>) factory.newInstance(null, new JsonObject(), null);
        assertNotNull(itNullClass);
        assertFalse(itNullClass.hasNext());

        // null JsonObject, non‑null class
        Iterator<?> itNullJson = (Iterator<?>) factory.newInstance(String.class, null, null);
        assertNotNull(itNullJson);
        assertFalse(itNullJson.hasNext());

        // null Resolver, others non‑null
        Iterator<?> itNullResolver = (Iterator<?>) factory.newInstance(Integer.class, new JsonObject(), null);
        assertNotNull(itNullResolver);
        assertFalse(itNullResolver.hasNext());
    }

    /**
     * Verify that multiple invocations of {@code newInstance} return the same
     * singleton iterator instance (as defined by {@code Collections.emptyIterator()}).
     */
    @Test
    public void testSingletonBehavior() {
        Iterator<?> first = (Iterator<?>) factory.newInstance(Object.class, new JsonObject(), null);
        Iterator<?> second = (Iterator<?>) factory.newInstance(Object.class, new JsonObject(), null);
        assertSame("EmptyIteratorFactory should return the singleton empty iterator", first, second);
    }

    /**
     * The empty iterator must throw {@link NoSuchElementException} when {@code next()}
     * is called.
     */
    @Test
    public void testNextThrowsNoSuchElementException() {
        Iterator<?> it = (Iterator<?>) factory.newInstance(Object.class, new JsonObject(), null);
        try {
            it.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }

    /**
     * The empty iterator must throw {@link UnsupportedOperationException} when {@code remove()}
     * is called.
     */
    @Test
    public void testRemoveThrowsUnsupportedOperationException() {
        Iterator<?> it = (Iterator<?>) factory.newInstance(Object.class, new JsonObject(), null);
        try {
            it.remove();
            fail("Calling remove() on an empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
