package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptySetFactoryTest {

    /**
     * The class under test – a simple factory that always returns
     * {@link Collections#emptySet()} regardless of the arguments.
     */
    private final EmptySetFactory factory = new EmptySetFactory();

    /**
     * Helper that obtains a fresh empty set from the factory.
     */
    private Set<?> getEmptySet(Class<?> clazz, JsonObject jsonObj, Resolver resolver) {
        Object result = factory.newInstance(clazz, jsonObj, resolver);
        assertTrue("Factory must return a Set", result instanceof Set);
        return (Set<?>) result;
    }

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testNewInstanceReturnsEmptySet() {
        Set<?> set = getEmptySet(Object.class, null, null);
        assertTrue("Returned set should be empty", set.isEmpty());
    }

    @Test
    public void testReturnedSetIsExactlyCollectionsEmptySet() {
        Set<?> set = getEmptySet(Set.class, null, null);
        // Collections.emptySet() returns a singleton; identity should match
        assertSame("Factory should return the exact Collections.emptySet() instance",
                Collections.emptySet(), set);
    }

    @Test
    public void testMultipleCallsReturnSameInstance() {
        Set<?> first = getEmptySet(String.class, null, null);
        Set<?> second = getEmptySet(Integer.class, null, null);
        assertSame("Repeated calls must return the same singleton instance", first, second);
    }

    // -----------------------------------------------------------------
    // Edge‑case / argument‑insensitivity tests
    // -----------------------------------------------------------------

    @Test
    public void testFactoryIgnoresClassArgument() {
        Set<?> setWithNullClass = getEmptySet(null, null, null);
        Set<?> setWithObjectClass = getEmptySet(Object.class, null, null);
        assertSame("Class argument must not affect the result", setWithNullClass, setWithObjectClass);
    }

    @Test
    public void testFactoryIgnoresJsonObjectArgument() {
        JsonObject dummy = new JsonObject(); // assuming a public no‑arg ctor exists
        Set<?> setWithJson = getEmptySet(Object.class, dummy, null);
        Set<?> setWithoutJson = getEmptySet(Object.class, null, null);
        assertSame("JsonObject argument must not affect the result", setWithJson, setWithoutJson);
    }

    @Test
    public void testFactoryIgnoresResolverArgument() {
        // Create a minimal concrete Resolver using an anonymous subclass.
        // Only the constructor is needed; the abstract methods are never called.
        Resolver dummyResolver = new Resolver(
                new ReadOptions(),
                new ReferenceTracker(),
                null) {
            @Override
            public void traverseFields(JsonObject jsonObj) {}
            @Override
            protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
            @Override
            protected void traverseCollection(JsonObject jsonObj) {}
            @Override
            protected void traverseArray(JsonObject jsonObj) {}
            @Override
            public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}
        };
        Set<?> setWithResolver = getEmptySet(Object.class, null, dummyResolver);
        Set<?> setWithoutResolver = getEmptySet(Object.class, null, null);
        assertSame("Resolver argument must not affect the result", setWithResolver, setWithoutResolver);
    }

    // -----------------------------------------------------------------
    // Immutability tests
    // -----------------------------------------------------------------

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedSetIsUnmodifiable_Add() {
        Set<?> set = getEmptySet(Object.class, null, null);
        // The cast is safe because we know the concrete type is a Set.
        @SuppressWarnings("unchecked")
        Set<Object> mutable = (Set<Object>) set;
        mutable.add(new Object()); // should throw
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedSetIsUnmodifiable_Remove() {
        Set<?> set = getEmptySet(Object.class, null, null);
        @SuppressWarnings("unchecked")
        Set<Object> mutable = (Set<Object>) set;
        mutable.remove(new Object()); // should throw
    }

    // -----------------------------------------------------------------
    // Null‑argument safety test
    // -----------------------------------------------------------------

    @Test
    public void testAllArgumentsNullDoesNotThrow() {
        // Ensure that passing null for every parameter does not result in NPE.
        Set<?> set = getEmptySet(null, null, null);
        assertTrue("Result should still be an empty set", set.isEmpty());
    }
}
