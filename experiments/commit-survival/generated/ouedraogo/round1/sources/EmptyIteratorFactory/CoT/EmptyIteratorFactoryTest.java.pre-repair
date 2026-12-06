package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class EmptyIteratorFactoryTest {

    /*** Helper concrete Resolver for testing – minimal implementation ***/
    private static class TestResolver extends Resolver {
        public TestResolver() {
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
        public void assignField(JsonObject jsonObj,
                                com.cedarsoftware.io.reflect.Injector injector,
                                Object rhs) {
            // no‑op
        }
    }

    /*** 1. List of public methods (including inherited defaults) ***/
    // public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
    // public default boolean isObjectFinal()
    // public default void gatherRemainingValues(Resolver resolver,
    //                                            JsonObject jObj,
    //                                            List<Object> arguments,
    //                                            Set<String> excludedFields)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testNewInstanceReturnsEmptyIterator() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();
        JsonObject dummyJson = new JsonObject();
        Resolver dummyResolver = new TestResolver();

        Object result = factory.newInstance(String.class, dummyJson, dummyResolver);
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an Iterator", result instanceof Iterator);

        @SuppressWarnings("unchecked")
        Iterator<Object> iterator = (Iterator<Object>) result;

        // The iterator must be the same instance as Collections.emptyIterator()
        assertSame("Should return the singleton empty iterator",
                Collections.emptyIterator(), iterator);

        assertFalse("empty iterator must have no next element", iterator.hasNext());

        try {
            iterator.next();
            fail("Calling next() on an empty iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        try {
            iterator.remove();
            fail("Calling remove() on an empty iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    @Test
    public void testNewInstanceWithNullParameters() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();

        // Pass null for all parameters – method does not use them
        Object result = factory.newInstance(null, null, null);
        assertNotNull("Result must not be null even when inputs are null", result);
        assertTrue("Result must still be an Iterator", result instanceof Iterator);

        @SuppressWarnings("unchecked")
        Iterator<Object> iterator = (Iterator<Object>) result;
        assertFalse("Returned iterator must be empty", iterator.hasNext());
    }

    /*** 3. Edge‑case and default‑method tests ***/

    @Test
    public void testIsObjectFinalDefault() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();
        // The default implementation in the interface is expected to return false.
        // If the library changes this expectation, the test will highlight it.
        assertFalse("Default isObjectFinal() should return false", factory.isObjectFinal());
    }

    @Test
    public void testGatherRemainingValuesDoesNotThrow() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();
        Resolver resolver = new TestResolver();
        JsonObject jsonObject = new JsonObject();

        List<Object> arguments = new ArrayList<>();
        Set<String> excludedFields = new HashSet<>();

        // The default implementation is a no‑op; it must not throw any exception.
        try {
            factory.gatherRemainingValues(resolver, jsonObject, arguments, excludedFields);
        } catch (Exception e) {
            fail("gatherRemainingValues should not throw, but threw: " + e);
        }

        // Ensure the collections remain unchanged (no‑op contract)
        assertTrue("arguments list should stay empty", arguments.isEmpty());
        assertTrue("excludedFields set should stay empty", excludedFields.isEmpty());
    }

    /*** 4. Additional sanity checks for iterator immutability ***/
    @Test
    public void testEmptyIteratorIsImmutable() {
        EmptyIteratorFactory factory = new EmptyIteratorFactory();
        Iterator<?> iterator = (Iterator<?>) factory.newInstance(Object.class, new JsonObject(), new TestResolver());

        // remove() must throw UnsupportedOperationException
        try {
            iterator.remove();
            fail("remove() on empty iterator must throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
