package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.NavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyNavigableSetFactoryTest {

    /**
     * Verify that {@code newInstance} returns the exact singleton instance
     * supplied by {@link Collections#emptyNavigableSet()}.
     */
    @Test
    public void testReturnsSingletonEmptyNavigableSet() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        // The class argument is irrelevant – pass NavigableSet.class for readability
        NavigableSet<?> set1 = (NavigableSet<?>) factory.newInstance(NavigableSet.class, null, null);
        NavigableSet<?> set2 = (NavigableSet<?>) factory.newInstance(NavigableSet.class, null, null);

        // The returned object must be a NavigableSet
        assertTrue("Result should be a NavigableSet", set1 instanceof NavigableSet);

        // It must be the exact singleton instance provided by Collections.emptyNavigableSet()
        assertSame("Factory should return Collections.emptyNavigableSet() singleton",
                Collections.emptyNavigableSet(), set1);

        // Re‑invoking the factory must return the same instance (singleton behaviour)
        assertSame("Subsequent calls must return the same singleton instance", set1, set2);
    }

    /**
     * The set returned by the factory must be empty and immutable.
     */
    @Test
    public void testEmptyAndImmutable() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        NavigableSet<String> emptySet = (NavigableSet<String>) factory.newInstance(NavigableSet.class,
                new JsonObject(), // non‑null JsonObject – should have no effect
                null);           // resolver is also unused

        // Verify emptiness
        assertTrue("Set should be empty", emptySet.isEmpty());
        assertEquals("Size must be 0", 0, emptySet.size());

        // Verify that iterator has no elements
        assertFalse("Iterator should have no elements", emptySet.iterator().hasNext());

        // Verify that the set does not contain any arbitrary element
        assertFalse("Set should not contain any element", emptySet.contains("anything"));

        // Verify immutability – any modification attempt must throw UnsupportedOperationException
        try {
            emptySet.add("test");
            fail("Adding to an emptyNavigableSet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            emptySet.remove("test");
            fail("Removing from an emptyNavigableSet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            emptySet.pollFirst();
            fail("pollFirst on an emptyNavigableSet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /**
     * Passing a {@code null} class argument must not cause a failure – the method
     * does not use the argument.
     */
    @Test
    public void testNullClassArgument() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        Object result = factory.newInstance(null, null, null);
        assertNotNull("Result must not be null even when class argument is null", result);
        assertTrue("Result must be a NavigableSet", result instanceof NavigableSet);
        assertTrue("Result must be empty", ((NavigableSet<?>) result).isEmpty());
    }

    /**
     * Ensure that providing non‑null {@code JsonObject} and {@code Resolver}
     * parameters does not alter the returned set.
     */
    @Test
    public void testNonNullParametersDoNotAffectResult() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        JsonObject dummyJson = new JsonObject(); // an actual JsonObject instance
        // Resolver is abstract; we cannot instantiate it, but we can safely pass null
        // because the factory implementation ignores it.
        NavigableSet<?> set = (NavigableSet<?>) factory.newInstance(NavigableSet.class, dummyJson, null);

        assertSame("Factory must still return the singleton empty set even with non‑null JsonObject",
                Collections.emptyNavigableSet(), set);
    }
}
