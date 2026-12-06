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

    @Test
    public void testNewInstanceReturnsEmptyEnumeration() {
        // Act
        Object result = factory.newInstance(Object.class, null, null);

        // Assert
        assertNotNull("Factory must not return null", result);
        assertTrue("Result must be an instance of Enumeration", result instanceof Enumeration);

        @SuppressWarnings("unchecked")
        Enumeration<Object> enumeration = (Enumeration<Object>) result;
        assertFalse("Empty enumeration should have no elements", enumeration.hasMoreElements());
    }

    @Test
    public void testEnumerationIsStatelessAndSingleton() {
        // Act
        Enumeration<?> first = (Enumeration<?>) factory.newInstance(String.class, null, null);
        Enumeration<?> second = (Enumeration<?>) factory.newInstance(Integer.class, null, null);

        // Assert
        // Collections.emptyEnumeration() returns the same singleton instance.
        assertSame("EmptyEnumerationFactory should return the same singleton instance", first, second);
    }

    @Test
    public void testEnumerationThrowsNoSuchElementExceptionOnNext() {
        // Act
        @SuppressWarnings("unchecked")
        Enumeration<Object> enumeration = (Enumeration<Object>) factory.newInstance(Object.class, null, null);

        // Assert
        assertFalse("Enumeration must report no more elements", enumeration.hasMoreElements());
        try {
            enumeration.nextElement();
            fail("Calling nextElement() on an empty enumeration should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // Expected path
        }
    }

    @Test
    public void testParametersAreIgnored() {
        // Prepare a JsonObject with some data
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("dummyKey", "dummyValue");

        // Resolver is not used by the factory; we can safely pass null
        Resolver resolver = null;

        // Act
        @SuppressWarnings("unchecked")
        Enumeration<Object> enumeration = (Enumeration<Object>) factory.newInstance(
                java.util.ArrayList.class, jsonObject, resolver);

        // Assert
        assertNotNull("Result should not be null even when JsonObject is supplied", enumeration);
        assertFalse("Enumeration must still be empty regardless of input JsonObject", enumeration.hasMoreElements());
    }

    @Test
    public void testFactoryWorksWithAllClassTypes() {
        Class<?>[] classes = {
                Object.class,
                String.class,
                Integer.class,
                java.util.Map.class,
                java.util.List.class,
                java.util.Set.class,
                java.util.Collection.class,
                java.util.Enumeration.class
        };

        for (Class<?> cls : classes) {
            Object result = factory.newInstance(cls, null, null);
            assertTrue("Result for class " + cls.getName() + " should be an Enumeration",
                    result instanceof Enumeration);
            @SuppressWarnings("unchecked")
            Enumeration<?> en = (Enumeration<?>) result;
            assertFalse("Enumeration for class " + cls.getName() + " must be empty", en.hasMoreElements());
        }
    }
}
