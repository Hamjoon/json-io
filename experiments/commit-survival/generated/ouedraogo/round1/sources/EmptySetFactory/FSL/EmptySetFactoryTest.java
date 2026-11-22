package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptySetFactoryTest {

    private final EmptySetFactory factory = new EmptySetFactory();

    /**
     * Verify that {@code newInstance} returns the singleton empty set provided by
     * {@link Collections#emptySet()} regardless of the arguments supplied.
     */
    @Test
    public void testNewInstanceReturnsEmptySetSingleton() {
        // Different class arguments – the implementation ignores them.
        Set<?> result1 = (Set<?>) factory.newInstance(Set.class, null, null);
        Set<?> result2 = (Set<?>) factory.newInstance(Object.class, new JsonObject(), null);
        Set<?> result3 = (Set<?>) factory.newInstance(String.class, null, new ResolverStub());

        // All results must be the same singleton instance.
        assertSame("All calls should return the same singleton instance", result1, result2);
        assertSame("All calls should return the same singleton instance", result1, result3);

        // The set must be empty.
        assertTrue("Returned set should be empty", result1.isEmpty());
        assertEquals("Returned set size should be 0", 0, result1.size());

        // The set must be equal to Collections.emptySet().
        assertEquals("Returned set should be equal to Collections.emptySet()", Collections.emptySet(), result1);
    }

    /**
     * Verify that the set returned by {@code newInstance} is immutable.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedSetIsImmutable() {
        Set<?> empty = (Set<?>) factory.newInstance(Set.class, null, null);
        // This operation must throw UnsupportedOperationException.
        empty.add("should fail");
    }

    /**
     * Verify that the returned set does not allow removal of elements.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedSetRemoveIsUnsupported() {
        Set<?> empty = (Set<?>) factory.newInstance(Set.class, null, null);
        empty.remove("any");
    }

    /**
     * Verify that the returned set does not support clear().
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedSetClearIsUnsupported() {
        Set<?> empty = (Set<?>) factory.newInstance(Set.class, null, null);
        empty.clear();
    }

    /**
     * Verify that the returned set reports correct behavior for contains() and iterator().
     */
    @Test
    public void testContainsAndIteratorBehavior() {
        Set<?> empty = (Set<?>) factory.newInstance(Set.class, null, null);
        assertFalse("Empty set must not contain any element", empty.contains("anything"));
        assertFalse("Iterator should have no next element", empty.iterator().hasNext());
    }

    /**
     * Simple stub implementation of {@link Resolver} used only to satisfy the method signature.
     * The stub does not need to provide any functional behavior because {@code EmptySetFactory}
     * does not interact with the resolver.
     */
    private static class ResolverStub extends Resolver {
        public ResolverStub() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No-op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No-op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No-op
        }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // No-op
        }
    }
}
