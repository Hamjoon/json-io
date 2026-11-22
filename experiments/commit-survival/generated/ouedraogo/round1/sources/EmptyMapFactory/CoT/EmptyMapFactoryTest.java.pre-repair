package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class EmptyMapFactoryTest {

    /**
     * Simple concrete Resolver implementation required for the tests.
     * All abstract methods are implemented as no‑ops because the EmptyMapFactory
     * does not use the resolver during map creation.
     */
    private static class StubResolver extends Resolver {
        public StubResolver() {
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
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // no‑op
        }
    }

    /**
     * 1. List of public methods in EmptyMapFactory
     * -------------------------------------------------
     * public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     *
     * (Inherited default methods from JsonReader.ClassFactory are not overridden,
     * therefore they are not the focus of this test suite.)
     */

    /**
     * Basic functionality test: the factory must always return
     * Collections.emptyMap() regardless of the supplied arguments.
     */
    @Test
    public void testNewInstanceReturnsEmptyMap() {
        EmptyMapFactory factory = new EmptyMapFactory();

        Class<?> dummyClass = String.class;
        JsonObject dummyJson = new JsonObject();   // default constructor is sufficient for the test
        Resolver dummyResolver = new StubResolver();

        Object result = factory.newInstance(dummyClass, dummyJson, dummyResolver);

        assertNotNull("Factory should never return null", result);
        assertTrue("Result must be a Map", result instanceof Map);
        Map<?, ?> map = (Map<?, ?>) result;
        assertTrue("Returned map must be empty", map.isEmpty());
        assertSame("Empty map should be the singleton from Collections.emptyMap()", Collections.emptyMap(), map);
    }

    /**
     * Edge‑case test: passing null for all parameters.
     * The implementation does not dereference any argument, so a null
     * should be accepted and still result in an empty immutable map.
     */
    @Test
    public void testNewInstanceWithNullArguments() {
        EmptyMapFactory factory = new EmptyMapFactory();

        Object result = factory.newInstance(null, null, null);

        assertNotNull("Factory should handle null arguments and not return null", result);
        assertTrue("Result must be a Map even when arguments are null", result instanceof Map);
        Map<?, ?> map = (Map<?, ?>) result;
        assertTrue("Returned map must be empty", map.isEmpty());
    }

    /**
     * Verify that the map returned by the factory is immutable.
     * Any attempt to modify it must throw UnsupportedOperationException.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testReturnedMapIsImmutable() {
        EmptyMapFactory factory = new EmptyMapFactory();

        Map<String, String> map = (Map<String, String>) factory.newInstance(Object.class, new JsonObject(), new StubResolver());

        // This operation must fail
        map.put("key", "value");
    }

    /**
     * Verify that multiple invocations of the factory return the same
     * singleton instance (the contract of Collections.emptyMap()).
     */
    @Test
    public void testSingletonBehavior() {
        EmptyMapFactory factory = new EmptyMapFactory();

        Map<?, ?> first = (Map<?, ?>) factory.newInstance(Object.class, new JsonObject(), new StubResolver());
        Map<?, ?> second = (Map<?, ?>) factory.newInstance(Integer.class, new JsonObject(), new StubResolver());

        assertSame("Both calls should return the exact same singleton instance", first, second);
    }

    /**
     * Additional sanity check: the map should report size 0 and
     * contain no keys or values even after calling methods that query
     * its contents.
     */
    @Test
    public void testMapContentQueries() {
        EmptyMapFactory factory = new EmptyMapFactory();

        Map<?, ?> map = (Map<?, ?>) factory.newInstance(Object.class, new JsonObject(), new StubResolver());

        assertEquals("Size must be 0", 0, map.size());
        assertFalse("containsKey must be false for any key", map.containsKey("any"));
        assertFalse("containsValue must be false for any value", map.containsValue("any"));
        assertNull("get must return null for any key", map.get("any"));
    }
}
