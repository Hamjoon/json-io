package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class EmptyMapFactoryTest {

    /**
     * Verify that {@link EmptyMapFactory#newInstance(Class, JsonObject, Resolver)}
     * always returns an immutable empty map, regardless of the arguments supplied.
     */
    @Test
    public void testNewInstanceReturnsEmptyMap() {
        EmptyMapFactory factory = new EmptyMapFactory();

        // Various permutations of arguments – they are deliberately ignored by the implementation.
        Object result1 = factory.newInstance(String.class, new JsonObject(), null);
        Object result2 = factory.newInstance(Map.class, null, null);
        Object result3 = factory.newInstance(Integer.class, new JsonObject(), new Resolver(null, null, null) {
            // Minimal concrete implementation – the methods are never invoked by EmptyMapFactory.
            @Override public void traverseFields(JsonObject jsonObj) {}
            @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
            @Override protected void traverseCollection(JsonObject jsonObj) {}
            @Override protected void traverseArray(JsonObject jsonObj) {}
            @Override public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {}
        });

        // All results must be a Map.
        assertTrue(result1 instanceof Map);
        assertTrue(result2 instanceof Map);
        assertTrue(result3 instanceof Map);

        // The map must be empty.
        Map<?, ?> map1 = (Map<?, ?>) result1;
        assertTrue(map1.isEmpty());
        assertEquals(0, map1.size());

        // The returned map must be equal to Collections.emptyMap().
        assertEquals(Collections.emptyMap(), map1);
        assertEquals(Collections.emptyMap(), result2);
        assertEquals(Collections.emptyMap(), result3);
    }

    /**
     * The map returned by {@code Collections.emptyMap()} is immutable.
     * Attempting to modify it must throw {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedMapIsImmutable() {
        EmptyMapFactory factory = new EmptyMapFactory();
        Map<String, String> map = (Map<String, String>) factory.newInstance(Object.class, new JsonObject(), null);
        // This operation must fail.
        map.put("key", "value");
    }

    /**
     * {@code Collections.emptyMap()} returns a singleton instance.
     * Multiple invocations of {@code newInstance} should therefore return the same object reference.
     */
    @Test
    public void testSingletonInstance() {
        EmptyMapFactory factory = new EmptyMapFactory();

        Map<?, ?> first = (Map<?, ?>) factory.newInstance(Object.class, new JsonObject(), null);
        Map<?, ?> second = (Map<?, ?>) factory.newInstance(Object.class, new JsonObject(), null);
        Map<?, ?> third = (Map<?, ?>) factory.newInstance(Object.class, new JsonObject(), null);

        // All references must point to the same singleton instance.
        assertSame(first, second);
        assertSame(second, third);
    }

    /**
     * Verify the default methods defined in {@link com.cedarsoftware.io.JsonReader.ClassFactory}
     * behave as documented (they are optional and should not throw).
     */
    @Test
    public void testDefaultInterfaceMethods() {
        EmptyMapFactory factory = new EmptyMapFactory();

        // The default implementation of isObjectFinal returns false.
        assertFalse(factory.isObjectFinal());

        // The default implementation of gatherRemainingValues is a no‑op.
        // It should complete without throwing any exception.
        factory.gatherRemainingValues(null, null, null, null);
    }
}
