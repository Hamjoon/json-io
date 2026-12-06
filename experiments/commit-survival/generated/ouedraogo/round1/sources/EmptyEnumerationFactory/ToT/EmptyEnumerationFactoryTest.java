package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Enumeration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EmptyEnumerationFactory}.
 *
 * <p>The class under test implements {@link JsonReader.ClassFactory} and its
 * {@code newInstance} method always returns {@link Collections#emptyEnumeration()}.
 * The test therefore focuses on:</p>
 *
 * <ul>
 *   <li>Correct type and behaviour of the returned {@code Enumeration}.</li>
 *   <li>Singleton nature of the returned instance.</li>
 *   <li>Robustness when the supplied arguments are {@code null}.</li>
 *   <li>Default methods inherited from {@code JsonReader.ClassFactory}
 *       ({@code isObjectFinal} and {@code gatherRemainingValues}).</li>
 * </ul>
 *
 * <p>No mocking is performed – all objects are created through real constructors
 * or factory methods that are part of the supplied API.</p>
 */
public class EmptyEnumerationFactoryTest {

    /**
     * Verify that {@code newInstance} returns an {@code Enumeration} that is
     * empty, of the correct type, and that the same singleton instance is
     * returned on subsequent calls.
     */
    @Test
    public void testNewInstanceReturnsEmptyEnumeration() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();

        // Call with all arguments null – the implementation ignores them.
        Object result1 = factory.newInstance(null, null, null);
        Object result2 = factory.newInstance(String.class, new JsonObject(), new DummyResolver());

        // The result must be a non‑null Enumeration.
        assertNotNull("Factory should never return null", result1);
        assertTrue("Result must be an Enumeration", result1 instanceof Enumeration);
        assertTrue("Result must be an Enumeration", result2 instanceof Enumeration);

        // Both calls must return the exact same singleton instance.
        assertSame("EmptyEnumerationFactory must return the shared empty enumeration",
                result1, result2);

        // Verify that the enumeration behaves as an empty one.
        Enumeration<?> enumeration = (Enumeration<?>) result1;
        assertFalse("hasMoreElements must be false for an empty enumeration", enumeration.hasMoreElements());
        try {
            enumeration.nextElement();
            fail("nextElement() on an empty enumeration should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // Expected behaviour.
        }
    }

    /**
     * The default {@code isObjectFinal} method should be callable and must not
     * throw an exception.  The specification of the default method in the
     * library returns {@code false}, but the test only asserts that the call
     * succeeds and returns a boolean.
     */
    @Test
    public void testIsObjectFinalDefaultBehavior() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        // The method is a default interface method – we only verify it runs.
        boolean result = factory.isObjectFinal();
        // According to the library's default implementation this is false.
        assertFalse("Default isObjectFinal should be false", result);
    }

    /**
     * The default {@code gatherRemainingValues} method is a no‑op.  The test
     * supplies mutable collections and ensures that after the call the
     * collections are unchanged and no exception is thrown.
     */
    @Test
    public void testGatherRemainingValuesDoesNothing() {
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();

        List<Object> arguments = new ArrayList<>();
        arguments.add("pre‑existing");

        Set<String> excludedFields = new HashSet<>();
        excludedFields.add("ignored");

        // The method should simply return without altering the collections.
        factory.gatherRemainingValues(new DummyResolver(), new JsonObject(), arguments, excludedFields);

        assertEquals("Arguments list must remain unchanged", 1, arguments.size());
        assertEquals("First element must be unchanged", "pre‑existing", arguments.get(0));

        assertEquals("Excluded fields set must remain unchanged", 1, excludedFields.size());
        assertTrue("Set must still contain the original entry", excludedFields.contains("ignored"));
    }

    /**
     * Helper concrete Resolver implementation required because {@code Resolver}
     * is abstract and cannot be instantiated directly.  The implementation merely
     * forwards to the protected constructor of {@code Resolver}.
     */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(new ReadOptions(), new ReferenceTracker(), null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op for testing.
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return o;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op for testing.
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op for testing.
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // No‑op for testing.
        }

        @Override
        public void traverseMap(JsonObject jsonObj) {
            // No‑op for testing.
        }
    }
}
