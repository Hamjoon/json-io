package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link Resolver#getSealedSupplier()}.
 */
public class Resolver_getSealedSupplier_8_SBTest {

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Create a mock of the abstract Resolver that calls real methods for concrete ones.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Load the (probably package‑private) inner class Resolver.SealedSupplier via reflection.
        Class<?> sealedSupplierClass = Class.forName("com.cedarsoftware.io.Resolver$SealedSupplier");

        // Create a mock instance of the inner class.
        Object mockSupplier = Mockito.mock(sealedSupplierClass);

        // Replace the private 'sealedSupplier' field with the mock.
        Field sealedSupplierField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedSupplierField.setAccessible(true);
        sealedSupplierField.set(resolver, mockSupplier);

        // Verify that the getter returns the same instance we injected.
        assertSame(
                "Resolver#getSealedSupplier() should return the injected SealedSupplier",
                mockSupplier,
                resolver.getSealedSupplier()
        );
    }
}
