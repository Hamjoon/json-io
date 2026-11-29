package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

/**
 * Tests for {@link Resolver#getSealedSupplier()}.
 *
 * The contract of {@code getSealedSupplier()} (as defined in json‑io) is that it returns a
 * non‑null {@link Supplier} which, when invoked, produces a fresh, mutable placeholder object
 * used for deserialising sealed (non‑instantiable) types.  The exact concrete type of the
 * placeholder is an implementation detail, but it must be a distinct object on each call.
 *
 * This test verifies:
 * <ul>
 *   <li>The method returns a non‑null {@code Supplier}.</li>
 *   <li>The supplier produces non‑null objects.</li>
 *   <li>Two successive calls to {@code Supplier#get()} yield different instances.</li>
 * </ul>
 */
public class Resolver_getSealedSupplier_8_STest {

    /**
     * Minimal concrete {@link Resolver} implementation used only for exercising
     * {@link Resolver#getSealedSupplier()}.  All abstract methods are given trivial
     * implementations because the test does not depend on their behaviour.
     */
    private static final class DummyResolver extends Resolver {
        @Override
        public Class<?> resolveClass(String className) {
            // Not needed for this test – return null to indicate “unknown”.
            return null;
        }

        @Override
        public String resolveClassName(Class<?> clazz) {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        public ClassLoader resolveClassLoader(Class<?> clazz) {
            // Not needed for this test – return the default class loader.
            return getClass().getClassLoader();
        }

        @Override
        public Object resolveObject(Object obj) {
            // Default behaviour – return the object unchanged.
            return obj;
        }
    }

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Use the dummy concrete resolver.
        Resolver resolver = new DummyResolver();

        // Obtain the sealed supplier.
        Supplier<?> sealedSupplier = resolver.getSealedSupplier();

        // Basic sanity checks.
        assertNotNull("Resolver#getSealedSupplier() must not return null", sealedSupplier);
        assertTrue("Returned object must be a Supplier", sealedSupplier instanceof Supplier);

        // The supplier should produce a fresh object each time.
        Object first = sealedSupplier.get();
        Object second = sealedSupplier.get();

        assertNotNull("First supplied object must not be null", first);
        assertNotNull("Second supplied object must not be null", second);
        assertNotSame("Two calls to the supplier must produce distinct objects", first, second);
    }
}
