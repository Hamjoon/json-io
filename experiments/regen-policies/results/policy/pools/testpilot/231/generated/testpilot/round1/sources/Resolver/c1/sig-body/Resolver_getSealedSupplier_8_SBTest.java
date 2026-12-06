package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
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
        // Create a Resolver instance (uses the public no‑arg constructor).
        Resolver resolver = new Resolver();

        // Create a mock SealedSupplier to inject.
        Resolver.SealedSupplier mockSupplier = Mockito.mock(Resolver.SealedSupplier.class);

        // Use reflection to replace the private 'sealedSupplier' field with the mock.
        Field sealedSupplierField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedSupplierField.setAccessible(true);
        sealedSupplierField.set(resolver, mockSupplier);

        // Verify that the getter returns the same instance we injected.
        assertSame("Resolver#getSealedSupplier() should return the injected SealedSupplier",
                mockSupplier, resolver.getSealedSupplier());
    }
}
