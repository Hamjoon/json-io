package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SealedSupplier_get_1_SUTest {

    @Test
    public void testGet() {
        // Arrange: create a mock Supplier that returns a fixed value
        @SuppressWarnings("unchecked")
        Supplier<String> mockSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn("cached-value");

        // Act: wrap the mock supplier with SealedSupplier (non‑generic)
        @SuppressWarnings("rawtypes")
        SealedSupplier sealed = new SealedSupplier(mockSupplier);

        // First call should invoke the underlying supplier
        Object firstObj = sealed.get();
        // Second call should return the cached value without invoking the supplier again
        Object secondObj = sealed.get();

        // Cast back to the expected type for assertions
        String first = (String) firstObj;
        String second = (String) secondObj;

        // Assert: both calls return the same (cached) value
        assertEquals("cached-value", first);
        assertSame(first, second);

        // Verify that the underlying supplier was called exactly once
        Mockito.verify(mockSupplier, Mockito.times(1)).get();
    }
}
