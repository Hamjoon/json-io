package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class EmptyListFactoryTest {

    /**
     * Minimal concrete Resolver required for the tests.
     * All abstract methods are implemented as no‑ops because the
     * EmptyListFactory does not use them.
     */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            // The protected constructor of Resolver expects three arguments.
            // Passing null is acceptable for the purpose of these tests.
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return o;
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

    private final EmptyListFactory factory = new EmptyListFactory();
    private final Resolver resolver = new DummyResolver();

    @Test
    public void testNewInstanceReturnsSingletonEmptyList() {
        JsonObject json = new JsonObject(); // empty JsonObject
        Object result = factory.newInstance(Object.class, json, resolver);

        // The factory must return the exact singleton instance from Collections.emptyList()
        assertSame("Factory should return Collections.emptyList() singleton", Collections.emptyList(), result);
        assertTrue("Returned object should be a List", result instanceof List);
    }

    @Test
    public void testReturnedListIsImmutable() {
        JsonObject json = new JsonObject();
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) factory.newInstance(String.class, json, resolver);

        // The list must be immutable – any modification should throw UnsupportedOperationException
        try {
            list.add("should fail");
            fail("Expected UnsupportedOperationException when adding to the empty list");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from the empty list");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    @Test
    public void testNewInstanceIgnoresInputParameters() {
        // Populate a JsonObject with arbitrary data to prove it is ignored.
        JsonObject json = new JsonObject();
        json.put("key1", "value1");
        json.put("key2", 12345);

        // Use a different class than Object to ensure the class argument is irrelevant.
        Class<?> arbitraryClass = java.util.ArrayList.class;

        Object result = factory.newInstance(arbitraryClass, json, resolver);
        assertSame(Collections.emptyList(), result);
    }

    @Test
    public void testIsObjectFinalDefaultImplementation() {
        // The default implementation of isObjectFinal() returns false.
        assertFalse("Default isObjectFinal() should be false", factory.isObjectFinal());
    }

    @Test
    public void testGatherRemainingValuesDoesNotAlterArguments() {
        JsonObject json = new JsonObject();
        json.put("a", 1);
        json.put("b", 2);

        List<Object> arguments = new ArrayList<>();
        arguments.add("existing");
        Set<String> excluded = new HashSet<>();
        excluded.add("ignored");

        // The default method should leave the arguments list untouched.
        factory.gatherRemainingValues(resolver, json, arguments, excluded);
        assertEquals("Arguments list size should remain unchanged", 1, arguments.size());
        assertEquals("First element should be unchanged", "existing", arguments.get(0));
    }
}
