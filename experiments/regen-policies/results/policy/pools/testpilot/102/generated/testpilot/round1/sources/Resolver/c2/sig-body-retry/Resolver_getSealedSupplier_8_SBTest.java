package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Resolver#getSealedSupplier()}.
 */
public class Resolver_getSealedSupplier_8_SBTest {

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Create a mock of the abstract Resolver that calls real methods.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Verify that the sealedSupplier field is initially null via reflection.
        Method getter = Resolver.class.getDeclaredMethod("getSealedSupplier");
        getter.setAccessible(true);
        assertNull("sealedSupplier should be null before any assignment", getter.invoke(resolver));

        // Load the (possibly non‑public) nested SealedSupplier class.
        Class<?> sealedSupplierClass = Class.forName("com.cedarsoftware.io.Resolver$SealedSupplier");

        // Create a mock instance of the nested SealedSupplier type.
        Object mockSupplier = Mockito.mock(sealedSupplierClass);

        // Inject the mock into the private field 'sealedSupplier' using reflection.
        Field field = Resolver.class.getDeclaredField("sealedSupplier");
        field.setAccessible(true);
        field.set(resolver, mockSupplier);

        // Verify that getSealedSupplier now returns the injected mock.
        Object returned = getter.invoke(resolver);
        assertSame("getSealedSupplier should return the injected mock", mockSupplier, returned);
    }
}
