package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link Resolver#getSealedSupplier()}.
 */
public class Resolver_getSealedSupplier_7_STest {

    /**
     * Minimal concrete Resolver implementation required for the test.
     * All abstract methods are implemented with simple, deterministic behaviour.
     */
    private static class TestResolver extends Resolver {
        @Override
        public Class resolveClass(String className) {
            try {
                return Class.forName(className);
            } catch (ClassNotFoundException e) {
                // For the purpose of this test we simply return null if the class cannot be found.
                return null;
            }
        }

        @Override
        public Class resolveClass(Class<?> clazz) {
            // Identity resolution – just return the supplied class.
            return clazz;
        }

        @Override
        public String resolveClassName(Class<?> clazz) {
            // Return the fully‑qualified name of the class.
            return clazz.getName();
        }

        @Override
        public String resolveClassName(String className) {
            // No transformation – return the name unchanged.
            return className;
        }
    }

    @Test
    public void testGetSealedSupplier() {
        // Arrange: create a concrete Resolver instance
        Resolver resolver = new TestResolver();

        // Act: obtain the sealed supplier (the concrete return type is Resolver.SealedSupplier)
        Resolver.SealedSupplier sealedSupplier = resolver.getSealedSupplier();

        // Assert: the supplier should not be null
        assertNotNull("The sealed supplier must not be null", sealedSupplier);

        // Act: invoke the supplier twice
        JsonObject first = sealedSupplier.get();
        JsonObject second = sealedSupplier.get();

        // Assert: each invocation should return a non‑null JsonObject
        assertNotNull("First JsonObject from supplier must not be null", first);
        assertNotNull("Second JsonObject from supplier must not be null", second);

        // Assert: the two JsonObject instances must be distinct (supplier creates a new instance each time)
        assertNotSame("Supplier should produce a new JsonObject on each call", first, second);

        // Assert: the JsonObject should initially be empty (no fields added yet)
        assertTrue("Newly created JsonObject should have no entries", first.isEmpty());
        assertTrue("Newly created JsonObject should have no entries", second.isEmpty());
    }
}
