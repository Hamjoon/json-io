package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@link Resolver#getSealedSupplier()} method.
 */
public class Resolver_getSealedSupplier_8_SBTest {

    @Test
    public void testGetSealedSupplier() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Create a mock of the (possibly non‑public) SealedSupplier type via reflection
        Field sealedSupplierField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedSupplierField.setAccessible(true);
        Class<?> sealedSupplierClass = sealedSupplierField.getType();
        Object mockSupplier = Mockito.mock(sealedSupplierClass);

        // Create a mock of the abstract Resolver that calls real methods where possible
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mock supplier into the private field
        sealedSupplierField.set(resolver, mockSupplier);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        // Use reflection to call the (possibly package‑private) getter
        Method getter = Resolver.class.getDeclaredMethod("getSealedSupplier");
        getter.setAccessible(true);
        Object returnedSupplier = getter.invoke(resolver);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertSame(
                "Resolver#getSealedSupplier should return the injected SealedSupplier",
                mockSupplier,
                returnedSupplier
        );
    }
}
