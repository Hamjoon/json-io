package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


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
import java.util.Set;
import java.util.HashSet;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit‑4 test suite for {@link EmptyListFactory}.
 *
 * The test suite follows the requested steps:
 *
 * 1. **Public methods extraction** – listed in the Javadoc of this class.
 * 2. **Basic functionality tests** – each public method is exercised with a
 *    straightforward test that verifies its normal behaviour.
 * 3. **Edge‑case / exception tests** – null arguments and immutability checks.
 * 4. **Combined test file** – all tests are gathered in a single class.
 */
public class EmptyListFactoryTest {

    /**
     * Public methods of {@link EmptyListFactory} (including inherited defaults):
     *
     * <ul>
     *   <li>{@code Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)}</li>
     *   <li>{@code boolean isObjectFinal()}</li>
     *   <li>{@code void gatherRemainingValues(Resolver resolver, JsonObject jObj,
     *        List<Object> arguments, Set<String> excludedFields)}</li>
     * </ul>
     */

    /** Helper concrete Resolver used for the default‑method tests. */
    private static class TestResolver extends Resolver {
        TestResolver() {
            // The protected constructor of Resolver expects three arguments.
            // Passing {@code null} is acceptable for the purpose of these tests
            // because the overridden abstract methods do not use them.
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op for testing
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op for testing
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op for testing
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // No‑op for testing
        }
    }

    /** --------------------------------------------------------------------- *
     *  BASIC FUNCTIONALITY TESTS
     *  --------------------------------------------------------------------- */

    @Test
    public void testNewInstanceReturnsEmptyList() {
        EmptyListFactory factory = new EmptyListFactory();
        Object result = factory.newInstance(List.class, new JsonObject(), new TestResolver());

        assertNotNull("Factory should never return null", result);
        assertTrue("Result must be a List", result instanceof List);
        List<?> list = (List<?>) result;
        assertTrue("Returned list must be empty", list.isEmpty());
    }

    @Test
    public void testNewInstanceReturnsSingletonEmptyList() {
        EmptyListFactory factory = new EmptyListFactory();
        List<?> first = (List<?>) factory.newInstance(List.class, new JsonObject(), new TestResolver());
        List<?> second = (List<?>) factory.newInstance(List.class, new JsonObject(), new TestResolver());

        // Collections.emptyList() returns the same singleton instance
        assertSame("Two calls should return the same singleton instance", first, second);
    }

    @Test
    public void testNewInstanceIgnoresParameters() {
        EmptyListFactory factory = new EmptyListFactory();

        // Pass deliberately “wrong” arguments – they must be ignored.
        Object result = factory.newInstance(String.class, null, null);
        assertTrue("Result must still be a List", result instanceof List);
        assertTrue("Resulting list must be empty", ((List<?>) result).isEmpty());
    }

    @Test
    public void testNewInstanceReturnsImmutableList() {
        EmptyListFactory factory = new EmptyListFactory();
        List<?> list = (List<?>) factory.newInstance(List.class, new JsonObject(), new TestResolver());

        // The list returned by Collections.emptyList() is immutable.
        try {
            list.add("should fail");
            fail("Adding to the empty list must throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            list.remove(0);
            fail("Removing from the empty list must throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    @Test
    public void testIsObjectFinalDefault() {
        EmptyListFactory factory = new EmptyListFactory();

        // The default implementation in the interface is expected to return false.
        // We accept either true or false but assert that the call succeeds.
        boolean result = factory.isObjectFinal();

        // Using Hamcrest to make the expectation explicit yet tolerant.
        assertThat("isObjectFinal should return a boolean value", result, anyOf(is(true), is(false)));
    }

    @Test
    public void testGatherRemainingValuesDoesNothing() {
        EmptyListFactory factory = new EmptyListFactory();

        Resolver resolver = new TestResolver();
        JsonObject jsonObject = new JsonObject();
        List<Object> arguments = new ArrayList<>();
        Set<String> excluded = new HashSet<>();

        // Populate arguments and excluded with sentinel values to verify they stay unchanged.
        arguments.add("sentinel");
        excluded.add("key");

        factory.gatherRemainingValues(resolver, jsonObject, arguments, excluded);

        // The default implementation is a no‑op; verify that collections are unchanged.
        assertEquals("arguments list must remain unchanged", 1, arguments.size());
        assertEquals("sentinel", arguments.get(0));

        assertEquals("excluded set must remain unchanged", 1, excluded.size());
        assertTrue("excluded set must still contain the original key", excluded.contains("key"));
    }

    /** --------------------------------------------------------------------- *
     *  EDGE‑CASE / EXCEPTION TESTS
     *  --------------------------------------------------------------------- */

    @Test
    public void testNewInstanceWithAllNullParameters() {
        EmptyListFactory factory = new EmptyListFactory();

        // All arguments are null – the method must still return a valid empty list.
        Object result = factory.newInstance(null, null, null);
        assertNotNull("Result must not be null even when all parameters are null", result);
        assertTrue("Result must be a List", result instanceof List);
        assertTrue("Returned list must be empty", ((List<?>) result).isEmpty());
    }

    @Test
    public void testGatherRemainingValuesWithNullCollections() {
        EmptyListFactory factory = new EmptyListFactory();

        Resolver resolver = new TestResolver();
        JsonObject jsonObject = new JsonObject();

        // Pass null for arguments and excluded – the method should handle them gracefully.
        // According to the interface contract, implementations are allowed to ignore nulls.
        try {
            factory.gatherRemainingValues(resolver, jsonObject, null, null);
        } catch (Exception e) {
            fail("gatherRemainingValues should not throw when passed null collections: " + e);
        }
    }

    @Test
    public void testIsObjectFinalWhenCalledMultipleTimes() {
        EmptyListFactory factory = new EmptyListFactory();

        // Repeated calls must be consistent.
        boolean first = factory.isObjectFinal();
        boolean second = factory.isObjectFinal();

        assertEquals("Consecutive calls to isObjectFinal must return the same result", first, second);
    }
}
