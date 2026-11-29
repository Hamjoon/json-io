package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SealedSupplier_get_1_SUTest {

    @Test
    public void testGet() {
        // Arrange: create a mock Supplier that returns a fixed value
        @SuppressWarnings("unchecked")
        Supplier<String> mockSupplier = mock(Supplier.class);
        when(mockSupplier.get()).thenReturn("expected");

        // Create the SealedSupplier wrapping the mock.
        // SealedSupplier is not a generic class, so we use the raw type and assign it to a generic Supplier reference.
        Supplier<String> sealed = new SealedSupplier(mockSupplier);

        // Act: invoke get() twice
        String firstCall = sealed.get();
        String secondCall = sealed.get();

        // Assert: both calls return the same expected value
        assertEquals("expected", firstCall);
        assertEquals("expected", secondCall);

        // Verify that the underlying supplier was invoked only once (sealed behavior)
        verify(mockSupplier, times(1)).get();
    }
}
