package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyIteratorFactoryTest {

    /**
     * Verify that {@code newInstance} returns an iterator that has no elements.
     */
    @Test
    public void testNewInstanceReturnsEmptyIterator() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();

        // Parameters are irrelevant – we use arbitrary values.
        Iterator<?> it = (Iterator<?>) factory.newInstance(String.class, new JsonObject(), null);

        assertNotNull("Iterator should not be null", it);
        assertFalse("Iterator should report no next element", it.hasNext());

        // next() must throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    /**
     * The iterator returned by {@code Collections.emptyIterator()} is a singleton.
     * Ensure that multiple calls to {@code newInstance} return the same instance.
     */
    @Test
    public void testEmptyIteratorIsSingleton() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();

        Iterator<?> it1 = (Iterator<?>) factory.newInstance(Object.class, new JsonObject(), null);
        Iterator<?> it2 = (Iterator<?>) factory.newInstance(Integer.class, new JsonObject(), null);
        Iterator<?> it3 = (Iterator<?>) factory.newInstance(null, null, null);

        // All references should point to the same singleton instance.
        assertSame("All calls should return the same iterator instance (singleton)", it1, it2);
        assertSame("All calls should return the same iterator instance (singleton)", it1, it3);
        // Verify that the singleton is indeed the one from Collections.
        assertSame("Factory should delegate to Collections.emptyIterator()", Collections.emptyIterator(), it1);
    }

    /**
     * Verify that the method completely ignores its arguments.
     * Passing {@code null} for any argument must still produce a valid empty iterator.
     */
    @Test
    public void testNewInstanceIgnoresParameters() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();

        // All arguments null
        Iterator<?> itNull = (Iterator<?>) factory.newInstance(null, null, null);
        assertNotNull("Iterator should not be null when all arguments are null", itNull);
        assertFalse(itNull.hasNext());

        // Different class types
        Iterator<?> itString = (Iterator<?>) factory.newInstance(String.class, new JsonObject(), null);
        Iterator<?> itNumber = (Iterator<?>) factory.newInstance(Number.class, new JsonObject(), null);
        assertSame("Iterator should be identical regardless of class argument", itString, itNumber);
    }

    /**
     * Ensure that the iterator returned is unmodifiable – any attempt to remove
     * an element must throw {@code UnsupportedOperationException}.
     */
    @Test
    public void testIteratorRemoveUnsupported() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();

        Iterator<?> it = (Iterator<?>) factory.newInstance(Object.class, new JsonObject(), null);
        assertFalse("Iterator should have no elements", it.hasNext());

        try {
            it.remove();
            fail("Calling remove() on an empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
