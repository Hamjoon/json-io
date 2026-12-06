package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class SealedSupplier_get_1_STest {

    @Test
    public void testGet() {
        // Arrange: create a mock Supplier that returns a distinct object each call
        Supplier<String> mockSupplier = Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn("sealed-value");

        // Act: wrap the mock supplier with SealedSupplier (raw type, as SealedSupplier is not generic)
        SealedSupplier sealed = new SealedSupplier(mockSupplier);

        // First call to get()
        Object firstObj = sealed.get();
        // Second call to get()
        Object secondObj = sealed.get();

        // Cast to String for easier assertions
        String first = (String) firstObj;
        String second = (String) secondObj;

        // Assert: both calls return the same (cached) value
        assertEquals("sealed-value", first);
        assertSame("SealedSupplier should cache the result and return the same instance",
                   first, second);

        // Verify that the underlying supplier was invoked only once
        Mockito.verify(mockSupplier, Mockito.times(1)).get();
    }
}
