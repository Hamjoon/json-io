package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Collections;
import java.util.Enumeration;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

public class EmptyEnumerationFactoryTest {

    private final EmptyEnumerationFactory factory = new EmptyEnumerationFactory();

    /**
     * Verify that {@code newInstance} never returns {@code null},
     * always returns an {@link Enumeration},
     * and that the returned enumeration is the singleton instance
     * provided by {@link Collections#emptyEnumeration()}.
     */
    @Test
    public void testNewInstanceReturnsSingletonEmptyEnumeration() {
        // parameters that are deliberately varied – they must not affect the result
        Class<?>[] classes = {String.class, Integer.class, Object.class, null};
        JsonObject[] jsonObjects = {new JsonObject(), null};
        Resolver[] resolvers = {null}; // Resolver is abstract; passing null is allowed because the method does not use it

        Enumeration<?> first = null;
        for (Class<?> c : classes) {
            for (JsonObject jo : jsonObjects) {
                for (Resolver r : resolvers) {
                    Object result = factory.newInstance(c, jo, r);
                    assertNotNull("Result should never be null", result);
                    assertTrue("Result must be an Enumeration", result instanceof Enumeration);
                    Enumeration<?> enumResult = (Enumeration<?>) result;

                    // All calls should return the same singleton instance
                    if (first == null) {
                        first = enumResult;
                    } else {
                        assertSame("EmptyEnumerationFactory must return the same singleton instance", first, enumResult);
                    }
                }
            }
        }
    }

    /**
     * The enumeration returned by {@code newInstance} must behave like an empty enumeration:
     * <ul>
     *   <li>{@code hasMoreElements()} returns {@code false}</li>
     *   <li>{@code nextElement()} throws {@link NoSuchElementException}</li>
     * </ul>
     */
    @Test
    public void testReturnedEnumerationIsEmpty() {
        Enumeration<?> emptyEnum = (Enumeration<?>) factory.newInstance(Object.class, new JsonObject(), null);
        assertFalse("hasMoreElements() must be false for an empty enumeration", emptyEnum.hasMoreElements());

        // The contract of Enumeration specifies that nextElement() must throw NoSuchElementException
        // when no more elements exist.
        try {
            emptyEnum.nextElement();
            fail("nextElement() should have thrown NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // Subsequent calls to hasMoreElements() must continue to return false
        assertFalse("hasMoreElements() must remain false after nextElement() attempt", emptyEnum.hasMoreElements());
    }

    /**
     * Verify that the factory method ignores the supplied {@link JsonObject}
     * and {@link Resolver} arguments – they do not affect the returned instance.
     */
    @Test
    public void testParametersAreIgnored() {
        JsonObject populated = new JsonObject();
        populated.put("key", "value");

        // Even with a populated JsonObject and a non‑null resolver (null is used here because Resolver is abstract),
        // the result must still be the empty enumeration.
        Enumeration<?> enum1 = (Enumeration<?>) factory.newInstance(String.class, populated, null);
        Enumeration<?> enum2 = (Enumeration<?>) factory.newInstance(String.class, null, null);

        assertSame("Both calls must return the same singleton empty enumeration", enum1, enum2);
        assertFalse(enum1.hasMoreElements());
    }

    /**
     * Ensure that the enumeration returned is the exact instance supplied by
     * {@link Collections#emptyEnumeration()} (i.e., it is the same object that
     * {@code Collections.emptyEnumeration()} would return).
     */
    @Test
    public void testMatchesCollectionsEmptyEnumeration() {
        Enumeration<?> fromFactory = (Enumeration<?>) factory.newInstance(Object.class, new JsonObject(), null);
        Enumeration<?> fromJDK = Collections.emptyEnumeration();
        assertSame("Factory should delegate to Collections.emptyEnumeration()", fromJDK, fromFactory);
    }
}
