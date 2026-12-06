package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class Resolver_getSealedSupplier_7_SBTest {

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Verify the default state – the sealed supplier should be null
        Resolver defaultResolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        assertNull("Default sealedSupplier should be null", defaultResolver.getSealedSupplier());

        // Create a mock Supplier (the actual type used for sealedSupplier)
        @SuppressWarnings("unchecked")
        Supplier<Object> mockSupplier = Mockito.mock(Supplier.class);

        // Inject the mock into the Resolver instance via reflection
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        Field sealedSupplierField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedSupplierField.setAccessible(true);
        sealedSupplierField.set(resolver, mockSupplier);

        // Verify that getSealedSupplier returns the injected mock
        assertSame("getSealedSupplier should return the injected mock", mockSupplier, resolver.getSealedSupplier());
    }
}
