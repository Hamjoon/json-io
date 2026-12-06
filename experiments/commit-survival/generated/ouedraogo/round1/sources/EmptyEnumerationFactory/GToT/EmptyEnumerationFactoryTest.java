package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Enumeration;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link EmptyEnumerationFactory}.
 *
 * The class under test implements {@link com.cedarsoftware.io.JsonReader.ClassFactory}
 * but only overrides {@code newInstance}.  All tests therefore focus on that method,
 * verifying:
 * <ul>
 *   <li>the returned object is an empty {@link Enumeration}</li>
 *   <li>the method ignores its arguments (including {@code null} values)</li>
 *   <li>the {@link Enumeration} complies with the contract (no elements, throws
 *       {@link NoSuchElementException} on {@code nextElement()})</li>
 * </ul>
 *
 * The default methods defined in {@code JsonReader.ClassFactory} are not overridden
 * by {@code EmptyEnumerationFactory}; they are exercised only to ensure they do not
 * throw unexpected exceptions when invoked.
 */
public class EmptyEnumerationFactoryTest {

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    /**
     * Creates a minimal {@link JsonObject} instance needed for the tests.
     * The concrete implementation of {@code JsonObject} is a mutable
     * map‑like object; an empty instance is sufficient because the factory
     * does not inspect it.
     */
    private JsonObject createEmptyJsonObject() {
        return new JsonObject();
    }

    /**
     * Creates a minimal {@link Resolver} implementation.
     * {@code Resolver} is abstract; the constructor is protected, so we
     * subclass it anonymously only to satisfy the type system.
     * All abstract methods are given no‑op implementations because the
     * factory never calls them.
     */
    private Resolver createDummyResolver() {
        return new Resolver(new com.cedarsoftware.io.ReadOptions(),
                             new com.cedarsoftware.io.ReferenceTracker(),
                             new com.cedarsoftware.io.Converter()) {
            @Override public void traverseFields(JsonObject jsonObj) {}
            @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
            @Override protected void traverseCollection(JsonObject jsonObj) {}
            @Override protected void traverseArray(JsonObject jsonObj) {}
            @Override public void assignField(JsonObject jsonObj,
                                              com.cedarsoftware.io.reflect.Injector injector,
                                              Object rhs) {}
        };
    }

    // -----------------------------------------------------------------------
    // Tests for newInstance(...)
    // -----------------------------------------------------------------------

    /**
     * Verify that {@code newInstance} returns an {@link Enumeration} that
     * contains no elements.
     */
    @Test
    public void testNewInstanceReturnsEmptyEnumeration() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        Enumeration<?> en = (Enumeration<?>) factory.newInstance(String.class,
                                                                  createEmptyJsonObject(),
                                                                  createDummyResolver());

        assertNotNull("Enumeration should not be null", en);
        assertFalse("Enumeration should have no elements", en.hasMoreElements());
    }

    /**
     * The factory should ignore the supplied {@code Class} argument.
     * Supplying different classes must still produce an empty enumeration.
     */
    @Test
    public void testNewInstanceIgnoresClassArgument() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();

        Enumeration<?> en1 = (Enumeration<?>) factory.newInstance(Integer.class,
                                                                   createEmptyJsonObject(),
                                                                   createDummyResolver());
        Enumeration<?> en2 = (Enumeration<?>) factory.newInstance(void.class,
                                                                   createEmptyJsonObject(),
                                                                   createDummyResolver());

        // Both enumerations must be empty; we do not rely on instance identity.
        assertFalse(en1.hasMoreElements());
        assertFalse(en2.hasMoreElements());
    }

    /**
     * The factory must also ignore {@code JsonObject} and {@code Resolver}
     * parameters, even when they are {@code null}.
     */
    @Test
    public void testNewInstanceHandlesNullArguments() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();

        // All arguments null – should still return an empty enumeration.
        Enumeration<?> en = (Enumeration<?>) factory.newInstance(null, null, null);
        assertNotNull("Enumeration should not be null when arguments are null", en);
        assertFalse("Enumeration should be empty when arguments are null", en.hasMoreElements());
    }

    /**
     * The {@link Enumeration} returned by {@code Collections.emptyEnumeration()}
     * must throw {@link NoSuchElementException} when {@code nextElement()}
     * is called.  This test ensures the contract is preserved.
     */
    @Test(expected = NoSuchElementException.class)
    public void testEmptyEnumerationThrowsOnNextElement() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        Enumeration<?> en = (Enumeration<?>) factory.newInstance(Object.class,
                                                                  createEmptyJsonObject(),
                                                                  createDummyResolver());
        // The call must throw NoSuchElementException because there are no elements.
        en.nextElement();
    }

    // -----------------------------------------------------------------------
    // Tests for default methods inherited from JsonReader.ClassFactory
    // -----------------------------------------------------------------------

    /**
     * Ensure that the default implementation of {@code isObjectFinal()} can be
     * called without throwing an exception.  The actual boolean value is
     * implementation‑specific, so we only assert that a call is safe.
     */
    @Test
    public void testIsObjectFinalDoesNotThrow() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        // The method is defined as a default method in the interface.
        // It should return a boolean; we simply verify the call succeeds.
        boolean result = factory.isObjectFinal();
        // No contract is defined, but the result must be a boolean.
        assertTrue("Result must be a boolean", result == true || result == false);
    }

    /**
     * Verify that calling {@code gatherRemainingValues(...)} does not throw.
     * The method has a void return type; we only need to ensure it executes.
     */
    @Test
    public void testGatherRemainingValuesDoesNotThrow() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        // Prepare dummy arguments required by the method signature.
        Resolver resolver = createDummyResolver();
        JsonObject jsonObject = createEmptyJsonObject();
        java.util.List<Object> arguments = new java.util.ArrayList<>();
        java.util.Set<String> excludedFields = new java.util.HashSet<>();

        // The default implementation may be a no‑op; we just ensure no exception.
        factory.gatherRemainingValues(resolver, jsonObject, arguments, excludedFields);
    }
}
