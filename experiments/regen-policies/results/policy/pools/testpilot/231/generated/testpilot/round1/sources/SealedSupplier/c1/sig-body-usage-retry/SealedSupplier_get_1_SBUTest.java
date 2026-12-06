package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class SealedSupplier_get_1_SBUTest {

    @Test
    public void testGet() {
        // Arrange: create a mock Supplier that always returns true
        Supplier<Boolean> mockSupplier = Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn(Boolean.TRUE);

        // Act: wrap the mock with a SealedSupplier (SealedSupplier is not generic)
        SealedSupplier sealedSupplier = new SealedSupplier(mockSupplier);

        // First call should return the supplied value
        Boolean firstResult = (Boolean) sealedSupplier.get();
        assertTrue("First call should return true", firstResult);

        // Subsequent calls should return the same value without invoking the underlying supplier again
        Boolean secondResult = (Boolean) sealedSupplier.get();
        assertTrue("Second call should also return true", secondResult);

        // Verify that the underlying supplier's get() was invoked exactly once (sealed after first call)
        Mockito.verify(mockSupplier, Mockito.times(1)).get();
    }
}
