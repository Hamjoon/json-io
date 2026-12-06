package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@link Resolver#getSealedSupplier()} method.
 */
public class Resolver_getSealedSupplier_8_SBTest {

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Arrange: create a mock of the nested SealedSupplier interface
        Resolver.SealedSupplier mockSupplier = Mockito.mock(Resolver.SealedSupplier.class);

        // Create a Resolver instance (uses the no‑arg constructor)
        Resolver resolver = new Resolver();

        // Use reflection to inject the mock into the private 'sealedSupplier' field
        Field sealedSupplierField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedSupplierField.setAccessible(true);
        sealedSupplierField.set(resolver, mockSupplier);

        // Act: retrieve the supplier via the public getter
        Resolver.SealedSupplier returnedSupplier = resolver.getSealedSupplier();

        // Assert: the returned instance is the same one we injected
        assertSame("Resolver#getSealedSupplier should return the injected SealedSupplier",
                mockSupplier, returnedSupplier);
    }
}
