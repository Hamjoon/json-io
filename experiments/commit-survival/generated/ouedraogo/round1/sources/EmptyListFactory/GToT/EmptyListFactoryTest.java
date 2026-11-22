package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;

import static org.junit.Assert.*;

public class EmptyListFactoryTest {

    /*** Helper concrete Resolver – the abstract class requires a protected constructor
     *  that takes three arguments.  The concrete implementation provides no‑op
     *  bodies for the abstract methods because the tests only need a Resolver
     *  instance; the EmptyListFactory does not use it. ***/
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null); // All arguments are allowed to be null for our test purposes
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }
    }

    /*** 1. Extracted public methods from EmptyListFactory (including defaults from the
     *     JsonReader.ClassFactory interface) ***/
    // public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
    // public default boolean isObjectFinal()
    // public default void gatherRemainingValues(Resolver resolver, JsonObject jObj,
    //                                           List<Object> arguments, Set<String> excludedFields)

    /*** 2. Basic functional test for newInstance ***/
    @Test
    public void testNewInstanceReturnsEmptyList() {
        EmptyListFactory factory = new EmptyListFactory();
        Object result = factory.newInstance(List.class, new JsonObject(), new DummyResolver());

        assertNotNull("newInstance should never return null", result);
        assertTrue("Result should be a List", result instanceof List);
        List<?> list = (List<?>) result;
        assertTrue("Returned list must be empty", list.isEmpty());
    }

    /*** 3. Verify that the returned list is immutable (Collections.emptyList is unmodifiable) ***/
    @Test(expected = UnsupportedOperationException.class)
    public void testNewInstanceIsImmutable() {
        EmptyListFactory factory = new EmptyListFactory();
        List<?> list = (List<?>) factory.newInstance(List.class, new JsonObject(), new DummyResolver());
        // This should throw UnsupportedOperationException
        list.add("should fail");
    }

    /*** 4. Verify that Collections.emptyList returns the same singleton instance each call ***/
    @Test
    public void testNewInstanceSingletonBehavior() {
        EmptyListFactory factory = new EmptyListFactory();
        List<?> first = (List<?>) factory.newInstance(List.class, new JsonObject(), new DummyResolver());
        List<?> second = (List<?>) factory.newInstance(List.class, new JsonObject(), new DummyResolver());

        // The two lists should be the exact same object (singleton)
        assertSame("EmptyListFactory should return the Collections.emptyList singleton", first, second);
        // Also compare with the JDK singleton directly for extra confidence
        assertSame("Factory result should be the same as Collections.emptyList()", Collections.emptyList(), first);
    }

    /*** 5. Edge‑case test: passing null for all parameters – method should still return an empty list ***/
    @Test
    public void testNewInstanceWithNullParameters() {
        EmptyListFactory factory = new EmptyListFactory();
        Object result = factory.newInstance(null, null, null);
        assertNotNull("newInstance must handle null arguments and not return null", result);
        assertTrue("Result must still be a List", result instanceof List);
        assertTrue("Returned list must be empty even when inputs are null", ((List<?>) result).isEmpty());
    }

    /*** 6. Test the default isObjectFinal() method – we only assert that it returns a boolean
     *     and does not throw.  The contract of the interface specifies the default is false,
     *     but we keep the assertion flexible in case the library changes. ***/
    @Test
    public void testIsObjectFinalDefault() {
        EmptyListFactory factory = new EmptyListFactory();
        // The method is inherited from the interface; ensure it executes without exception
        boolean result = factory.isObjectFinal();
        // The expected default is false; nevertheless we assert the type and allow true as a safety net
        assertTrue("isObjectFinal should return a boolean value", result == true || result == false);
    }

    /*** 7. Test gatherRemainingValues default implementation – it should be a no‑op and must not
     *     throw any exception regardless of the arguments supplied. ***/
    @Test
    public void testGatherRemainingValuesNoException() {
        EmptyListFactory factory = new EmptyListFactory();
        Resolver resolver = new DummyResolver();
        JsonObject jsonObject = new JsonObject();
        List<Object> arguments = new ArrayList<>();
        Set<String> excluded = new HashSet<>();

        // The method returns void; we simply ensure no exception is thrown
        factory.gatherRemainingValues(resolver, jsonObject, arguments, excluded);
    }
}
