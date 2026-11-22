package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.NavigableSet;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyNavigableSetFactoryTest {

    /** 
     * Helper concrete Resolver so we can pass a non‑null instance to the factory. 
     * All abstract methods are given trivial implementations because the factory 
     * does not interact with the Resolver.
     */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);
        }
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}
        @Override public boolean valueToTarget(JsonObject jsonObject) { return false; }
        @Override public boolean isConvertable(Class<?> type) { return false; }
    }

    @Test
    public void testNewInstanceReturnsEmptyNavigableSet() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        Object result = factory.newInstance(Set.class, new JsonObject(), null);

        // Verify the result is a NavigableSet and it is empty
        assertTrue("Result should be an instance of NavigableSet", result instanceof NavigableSet);
        NavigableSet<?> set = (NavigableSet<?>) result;
        assertTrue("Set should be empty", set.isEmpty());
    }

    @Test
    public void testReturnedSetIsImmutable() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        NavigableSet<String> set = (NavigableSet<String>) factory.newInstance(Set.class, new JsonObject(), null);

        // The set returned by Collections.emptyNavigableSet() is immutable.
        try {
            set.add("test");
            fail("Adding to the empty navigable set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        try {
            set.remove("anything");
            fail("Removing from the empty navigable set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testMultipleCallsReturnSameInstance() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        NavigableSet<?> first = (NavigableSet<?>) factory.newInstance(Set.class, new JsonObject(), null);
        NavigableSet<?> second = (NavigableSet<?>) factory.newInstance(Set.class, new JsonObject(), null);

        // Collections.emptyNavigableSet() is a singleton; the factory should return the same instance each time.
        assertSame("Factory should return the same singleton instance on each call", first, second);
    }

    @Test
    public void testParametersAreIgnoredEvenWhenNonNull() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        JsonObject dummyJson = new JsonObject();
        dummyJson.put("key", "value");

        Resolver dummyResolver = new DummyResolver();

        // Pass a concrete class that is not a Set, a populated JsonObject and a non‑null Resolver.
        Object result = factory.newInstance(java.util.TreeMap.class, dummyJson, dummyResolver);

        // The factory should still return an empty NavigableSet.
        assertTrue(result instanceof NavigableSet);
        assertTrue(((Set<?>) result).isEmpty());
    }

    @Test
    public void testNullClassArgumentIsHandledGracefully() {
        EmptyNavigableSetFactory factory = new EmptyNavigableSetFactory();

        // Pass null as the Class argument – the implementation does not use it.
        Object result = factory.newInstance(null, new JsonObject(), null);

        assertTrue("Result should still be a NavigableSet even when class argument is null",
                result instanceof NavigableSet);
        assertTrue("Returned set must be empty", ((Set<?>) result).isEmpty());
    }
}
