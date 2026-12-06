package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that {@link Resolver#getReferences()} never returns {@code null}
 * and that repeated calls return the same {@link ReferenceTracker} instance.
 *
 * The original test failed because {@code Resolver} is abstract in this
 * version of the library.  To keep the test focused on the behaviour of
 * {@code getReferences()} we create a minimal concrete subclass that
 * implements the abstract contract with no‑op methods.
 */
public class Resolver_getReferences_2_SBTest {

    /** Minimal concrete implementation of the abstract {@link Resolver}. */
    private static class SimpleResolver extends Resolver {
        @Override
        public void addReference(Object o) {
            // No‑op – not needed for this test
        }

        @Override
        public Object resolve(Object o) {
            // No‑op – not needed for this test
            return null;
        }
    }

    @Test
    public void testGetReferences() {
        // Use the concrete subclass instead of trying to instantiate the abstract class.
        Resolver resolver = new SimpleResolver();

        // The ReferenceTracker returned by getReferences() must never be null.
        assertNotNull(
                "Resolver.getReferences() should return a non‑null ReferenceTracker",
                resolver.getReferences()
        );

        // Subsequent calls must return the same instance (the internal field is returned, not a copy).
        assertSame(
                "Resolver.getReferences() should return the same ReferenceTracker instance on repeated calls",
                resolver.getReferences(),
                resolver.getReferences()
        );
    }
}
