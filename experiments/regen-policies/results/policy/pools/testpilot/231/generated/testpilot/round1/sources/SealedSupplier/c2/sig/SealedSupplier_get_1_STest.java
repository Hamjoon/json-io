package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class SealedSupplier_get_1_STest {

    @Test
    public void testGet() {
        // Arrange: create a mock Supplier that returns a known value
        @SuppressWarnings("unchecked")
        Supplier<String> mockSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn("expected-value");

        // Act: wrap the mock supplier in a SealedSupplier and invoke get() twice
        SealedSupplier<String> sealed = new SealedSupplier<>(mockSupplier);
        String firstCall = sealed.get();
        String secondCall = sealed.get();

        // Assert: both calls return the same value
        assertEquals("expected-value", firstCall);
        assertEquals("expected-value", secondCall);

        // Verify: the underlying supplier's get() method was invoked exactly once
        Mockito.verify(mockSupplier, Mockito.times(1)).get();
    }
}
