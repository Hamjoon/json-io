package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.Supplier;

public class SealedSupplier_get_1_STest {

    @Test
    public void testGet() {
        // Arrange: create a mock Supplier that returns true
        Supplier<Boolean> mockSupplier = Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn(Boolean.TRUE);

        // Create the SealedSupplier wrapping the mock.
        // SealedSupplier is not generic, but it implements Supplier,
        // so we can reference it via the generic Supplier interface.
        Supplier<Boolean> sealed = new SealedSupplier(mockSupplier);

        // Act: invoke get() twice
        Boolean first = sealed.get();
        Boolean second = sealed.get();

        // Assert: both calls return the expected value
        assertThat(first, Matchers.is(Boolean.TRUE));
        assertThat(second, Matchers.is(Boolean.TRUE));

        // Verify that the underlying supplier was invoked only once (sealed behavior)
        Mockito.verify(mockSupplier, Mockito.times(1)).get();
    }
}
