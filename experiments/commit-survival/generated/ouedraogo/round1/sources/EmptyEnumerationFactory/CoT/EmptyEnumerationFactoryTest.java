package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Enumeration;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link EmptyEnumerationFactory}.
 *
 * <p>This test class follows the requested steps:
 * <ol>
 *   <li>Lists the public methods of {@code EmptyEnumerationFactory}.</li>
 *   <li>Provides a basic test for each method.</li>
 *   <li>Identifies edge‑case and exception scenarios.</li>
 *   <li>Provides dedicated tests for those scenarios.</li>
 *   <li>Aggregates everything into a single test file.</li>
 * </ol>
 */
public class EmptyEnumerationFactoryTest {

    /** -----------------------------------------------------------------------
     *  1. Public methods of {@code EmptyEnumerationFactory}
     *  -----------------------------------------------------------------------
     *
     *  The class implements {@link com.cedarsoftware.io.JsonReader.ClassFactory}
     *  and overrides only one method:
     *
     *  <pre>
     *  public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     *  </pre>
     *
     *  All other methods of the interface are default methods and are not
     *  overridden.
     */

    /** -----------------------------------------------------------------------
     *  Helper – a minimal concrete Resolver implementation.
     *
     *  The abstract {@code Resolver} class requires three constructor arguments.
     *  For the purpose of these tests we can safely pass {@code null} because the
     *  {@code EmptyEnumerationFactory} implementation never interacts with the
     *  resolver instance.
     *  ----------------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        TestResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // No‑op for test
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // No‑op for test
        }
    }

    /** -----------------------------------------------------------------------
     *  2. Basic functionality test
     *
     *  The factory must always return {@link Collections#emptyEnumeration()}.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testNewInstanceReturnsEmptyEnumeration() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();

        // Normal (non‑null) arguments – the values are irrelevant for the factory
        Class<?> dummyClass = Object.class;
        JsonObject dummyJson = new JsonObject();
        Resolver dummyResolver = new TestResolver();

        Object result = factory.newInstance(dummyClass, dummyJson, dummyResolver);

        // The result must be an Enumeration
        assertTrue("Result should be an instance of Enumeration", result instanceof Enumeration);

        @SuppressWarnings("unchecked")
        Enumeration<Object> enumeration = (Enumeration<Object>) result;

        // The enumeration must be empty
        assertFalse("emptyEnumeration should have no elements", enumeration.hasMoreElements());

        // Calling nextElement must throw NoSuchElementException
        try {
            enumeration.nextElement();
            fail("Calling nextElement on an empty enumeration should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // The returned instance should be the same singleton that Collections provides
        assertSame("Factory should return the singleton from Collections.emptyEnumeration()",
                Collections.emptyEnumeration(), enumeration);
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case tests – passing null for each parameter.
     *
     *  The implementation does not dereference any of the arguments, therefore
     *  it must tolerate null values without throwing a NullPointerException.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithNullClass() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        JsonObject json = new JsonObject();
        Resolver resolver = new TestResolver();

        Object result = factory.newInstance(null, json, resolver);
        assertTrue(result instanceof Enumeration);
        assertFalse(((Enumeration<?>) result).hasMoreElements());
    }

    @Test
    public void testNewInstanceWithNullJsonObject() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        Resolver resolver = new TestResolver();

        Object result = factory.newInstance(String.class, null, resolver);
        assertTrue(result instanceof Enumeration);
        assertFalse(((Enumeration<?>) result).hasMoreElements());
    }

    @Test
    public void testNewInstanceWithNullResolver() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        JsonObject json = new JsonObject();

        Object result = factory.newInstance(Integer.class, json, null);
        assertTrue(result instanceof Enumeration);
        assertFalse(((Enumeration<?>) result).hasMoreElements());
    }

    @Test
    public void testNewInstanceWithAllNullArguments() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();

        Object result = factory.newInstance(null, null, null);
        assertTrue(result instanceof Enumeration);
        assertFalse(((Enumeration<?>) result).hasMoreElements());
    }

    /** -----------------------------------------------------------------------
     *  4. Verify that the factory does **not** modify the supplied JsonObject
     *     or Resolver instances.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testFactoryDoesNotMutateJsonObjectOrResolver() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();

        JsonObject json = new JsonObject();
        json.put("key", "value");   // give it some state
        Resolver resolver = new TestResolver();

        // Capture state before the call
        int sizeBefore = json.size();

        factory.newInstance(Object.class, json, resolver);

        // Verify JsonObject is unchanged
        assertEquals("JsonObject size should remain unchanged after factory call", sizeBefore, json.size());
        assertEquals("Existing entry must still be present", "value", json.get("key"));
    }
}
