package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.Collections;
import java.util.NavigableSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class EmptyNavigableSetFactoryTest {

    /**
     * Helper method to obtain a fresh instance of the factory.
     */
    private EmptyNavigableSetFactory factory() {
        return new EmptyNavigableSetFactory();
    }

    /**
     * Verify that {@code newInstance} returns the singleton empty navigable set
     * regardless of the arguments supplied (including nulls).
     */
    @Test
    public void testNewInstanceReturnsEmptyNavigableSet() {
        EmptyNavigableSetFactory factory = factory();

        // The method signature allows nulls; the implementation ignores them.
        Object result = factory.newInstance(null, null, null);

        assertNotNull("Factory should never return null", result);
        assertTrue("Result must be a NavigableSet", result instanceof NavigableSet);

        @SuppressWarnings("unchecked")
        NavigableSet<String> set = (NavigableSet<String>) result;

        // The set must be empty.
        assertTrue("Set should be empty", set.isEmpty());
        assertEquals("Size must be zero", 0, set.size());

        // The set must be the same singleton instance returned by Collections.emptyNavigableSet().
        NavigableSet<String> expected = Collections.emptyNavigableSet();
        assertSame("Factory should return the Collections.emptyNavigableSet singleton", expected, set);
    }

    /**
     * The empty navigable set returned by the factory must be immutable.
     * Any attempt to modify it should result in {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedSetIsImmutable() {
        EmptyNavigableSetFactory factory = factory();
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> set = (NavigableSet<Integer>) factory.newInstance(null, null, null);

        // This operation must throw UnsupportedOperationException.
        set.add(42);
    }

    /**
     * Verify that the comparator of the empty set is {@code null}
     * (the natural ordering comparator for an empty set).
     */
    @Test
    public void testComparatorIsNull() {
        EmptyNavigableSetFactory factory = factory();
        @SuppressWarnings("unchecked")
        NavigableSet<Object> set = (NavigableSet<Object>) factory.newInstance(null, null, null);
        assertNull("Comparator of an empty navigable set should be null", set.comparator());
    }

    /**
     * The empty set must be equal to any other empty navigable set and must have
     * the same hash code as {@link Collections#emptyNavigableSet()}.
     */
    @Test
    public void testEqualityAndHashCode() {
        EmptyNavigableSetFactory factory = factory();
        @SuppressWarnings("unchecked")
        NavigableSet<String> produced = (NavigableSet<String>) factory.newInstance(null, null, null);
        NavigableSet<String> reference = Collections.emptyNavigableSet();

        assertEquals("Produced set should be equal to reference empty set", reference, produced);
        assertEquals("Hash codes should match", reference.hashCode(), produced.hashCode());
    }

    /**
     * The default implementation of {@code isObjectFinal()} in the
     * {@link com.cedarsoftware.io.JsonReader.ClassFactory} interface returns {@code false}.
     * This test asserts that behaviour for this factory.
     */
    @Test
    public void testIsObjectFinalDefault() {
        EmptyNavigableSetFactory factory = factory();
        // The method is a default method on the interface; we can call it directly.
        assertFalse("Default isObjectFinal should be false", factory.isObjectFinal());
    }

    /**
     * The default implementation of {@code gatherRemainingValues} is a no‑op.
     * Ensure that invoking it does not throw and does not modify the supplied collections.
     */
    @Test
    public void testGatherRemainingValuesNoOp() {
        EmptyNavigableSetFactory factory = factory();

        // Prepare mutable collections that we will pass to the method.
        List<Object> arguments = new ArrayList<>();
        Set<String> excludedFields = new HashSet<>();

        // Add sentinel values that should remain unchanged after the call.
        arguments.add("sentinel");
        excludedFields.add("field");

        // The method should complete without throwing.
        factory.gatherRemainingValues(null, null, arguments, excludedFields);

        // Verify that the collections are untouched.
        assertEquals("Arguments list should retain its original size", 1, arguments.size());
        assertEquals("Arguments list content unchanged", "sentinel", arguments.get(0));
        assertEquals("Excluded fields set should retain its original size", 1, excludedFields.size());
        assertTrue("Excluded fields set content unchanged", excludedFields.contains("field"));
    }

    /**
     * Verify that the factory can be used through the {@link JsonReader.ClassFactory}
     * reference type without loss of functionality.
     */
    @Test
    public void testFactoryViaInterfaceReference() {
        com.cedarsoftware.io.JsonReader.ClassFactory factory = new EmptyNavigableSetFactory();

        // The call should behave exactly as the concrete implementation.
        Object result = factory.newInstance(Object.class, new JsonObject(), null);
        assertTrue("Result must be a NavigableSet", result instanceof NavigableSet);
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> set = (NavigableSet<Integer>) result;
        assertTrue("Set must be empty", set.isEmpty());
    }
}
