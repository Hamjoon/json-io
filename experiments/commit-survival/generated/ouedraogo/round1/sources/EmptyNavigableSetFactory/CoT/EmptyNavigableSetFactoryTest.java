package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.NavigableSet;
import java.util.Iterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyNavigableSetFactoryTest {

    /**
     * List of public methods in {@link EmptyNavigableSetFactory}.
     *
     * <pre>
     * public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     * </pre>
     */

    /**
     * Basic functionality test – the factory must return an empty {@link NavigableSet}
     * produced by {@link Collections#emptyNavigableSet()}.
     */
    @Test
    public void testNewInstanceReturnsEmptyNavigableSet() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        // normal (non‑null) arguments
        Class<?> dummyClass = java.util.HashSet.class;
        JsonObject dummyJson = new JsonObject();
        Resolver dummyResolver = null; // not used by the implementation

        Object result = factory.newInstance(dummyClass, dummyJson, dummyResolver);
        assertNotNull("Factory must not return null", result);
        assertTrue("Result must be a NavigableSet", result instanceof NavigableSet);

        NavigableSet<?> set = (NavigableSet<?>) result;
        assertTrue("Returned set must be empty", set.isEmpty());
        assertEquals("Size of the returned set must be 0", 0, set.size());
    }

    /**
     * The method should ignore all input parameters – even when they are {@code null}.
     */
    @Test
    public void testNewInstanceIgnoresParameters() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        // all arguments null
        Object result = factory.newInstance(null, null, null);
        assertNotNull("Factory must handle null arguments and not return null", result);
        assertTrue("Result must still be a NavigableSet", result instanceof NavigableSet);
        assertTrue("Returned set must be empty", ((NavigableSet<?>) result).isEmpty());
    }

    /**
     * The set returned by {@code Collections.emptyNavigableSet()} is immutable.
     * Any attempt to modify it must throw {@link UnsupportedOperationException}.
     */
    @Test
    public void testReturnedSetIsImmutable() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();
        NavigableSet<?> set = (NavigableSet<?>) factory.newInstance(Object.class, new JsonObject(), null);

        // add
        try {
            set.add("any");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // remove
        try {
            set.remove("any");
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // pollFirst
        try {
            set.pollFirst();
            fail("pollFirst() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * {@link Collections#emptyNavigableSet()} returns a singleton instance.
     * The factory must return that exact instance each time.
     */
    @Test
    public void testReturnedSetIsSingleton() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        NavigableSet<?> first = (NavigableSet<?>) factory.newInstance(String.class, new JsonObject(), null);
        NavigableSet<?> second = (NavigableSet<?>) factory.newInstance(Integer.class, new JsonObject(), null);
        NavigableSet<?> expected = Collections.emptyNavigableSet();

        assertSame("Factory must return the singleton emptyNavigableSet instance (first call)", expected, first);
        assertSame("Factory must return the singleton emptyNavigableSet instance (second call)", expected, second);
    }

    /**
     * Verify some typical {@link NavigableSet} navigation methods behave as specified
     * for an empty set.
     */
    @Test
    public void testReturnedSetNavigableOperations() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();
        NavigableSet<Integer> set = (NavigableSet<Integer>) factory.newInstance(Integer.class, new JsonObject(), null);

        assertNull("lower() on empty set must return null", set.lower(10));
        assertNull("floor() on empty set must return null", set.floor(10));
        assertNull("ceiling() on empty set must return null", set.ceiling(10));
        assertNull("higher() on empty set must return null", set.higher(10));

        assertTrue("descendingSet() must also be empty", set.descendingSet().isEmpty());

        Iterator<Integer> it = set.iterator();
        assertFalse("Iterator must have no elements", it.hasNext());
    }
}
