package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.Collections;
import java.util.NavigableSet;

import static org.junit.Assert.*;

public class EmptyNavigableSetFactoryTest {

    /**
     * Minimal concrete Resolver implementation required only so that we can
     * instantiate a Resolver object for the tests. The implementation does not
     * perform any real work because {@link EmptyNavigableSetFactory#newInstance}
     * never invokes Resolver methods.
     */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // no‑op
        }
    }

    /**
     * Basic functional test – the factory must return an empty, immutable
     * {@link NavigableSet}. The returned set should be the same singleton
     * instance provided by {@link Collections#emptyNavigableSet()}.
     */
    @Test
    public void testNewInstanceReturnsEmptyNavigableSet() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();
        JsonObject dummyJson = new JsonObject();          // content irrelevant
        Resolver dummyResolver = new DummyResolver();

        Object result = factory.newInstance(NavigableSet.class, dummyJson, dummyResolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result must be a NavigableSet", result instanceof NavigableSet);
        NavigableSet<?> set = (NavigableSet<?>) result;
        assertTrue("Set must be empty", set.isEmpty());
        assertSame("Factory must return the singleton instance from Collections",
                Collections.emptyNavigableSet(), set);
    }

    /**
     * Edge‑case test – the method does not depend on any of its arguments,
     * therefore passing {@code null} for each parameter must still succeed
     * and return the same empty navigable set.
     */
    @Test
    public void testNewInstanceWithNullParameters() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        Object result = factory.newInstance(null, null, null);

        assertNotNull("Result must not be null even when all arguments are null", result);
        assertTrue("Result must be a NavigableSet", result instanceof NavigableSet);
        NavigableSet<?> set = (NavigableSet<?>) result;
        assertTrue("Returned set must be empty", set.isEmpty());
    }

    /**
     * Verifies that the empty set returned is truly immutable – any attempt to
     * modify it must throw {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedSetIsUnmodifiable() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();
        JsonObject dummyJson = new JsonObject();
        Resolver dummyResolver = new DummyResolver();

        @SuppressWarnings("unchecked")
        NavigableSet<String> set = (NavigableSet<String>) factory.newInstance(NavigableSet.class, dummyJson, dummyResolver);
        // This operation must fail
        set.add("should fail");
    }

    /**
     * Confirms the singleton property of {@link Collections#emptyNavigableSet()}:
     * multiple invocations of the factory must return the exact same object
     * (reference equality), not merely an equal but distinct set.
     */
    @Test
    public void testSingletonBehaviour() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();
        JsonObject json1 = new JsonObject();
        JsonObject json2 = new JsonObject();
        Resolver resolver1 = new DummyResolver();
        Resolver resolver2 = new DummyResolver();

        Object first = factory.newInstance(NavigableSet.class, json1, resolver1);
        Object second = factory.newInstance(NavigableSet.class, json2, resolver2);

        assertSame("Factory should return the same singleton instance on each call", first, second);
    }
}
