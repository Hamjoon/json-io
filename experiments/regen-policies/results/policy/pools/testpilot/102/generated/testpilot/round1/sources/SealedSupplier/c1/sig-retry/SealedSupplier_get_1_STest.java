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
        Supplier<String> mockSupplier = Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn("expectedValue");

        // Act: wrap the mock in a SealedSupplier and invoke get()
        @SuppressWarnings("unchecked")
        SealedSupplier sealedSupplier = new SealedSupplier(mockSupplier);
        Object actual = sealedSupplier.get();

        // Assert: the value returned by SealedSupplier#get() matches the mock's value
        assertEquals("expectedValue", actual);

        // Verify that the underlying supplier's get() method was called exactly once
        Mockito.verify(mockSupplier, Mockito.times(1)).get();
    }
}
