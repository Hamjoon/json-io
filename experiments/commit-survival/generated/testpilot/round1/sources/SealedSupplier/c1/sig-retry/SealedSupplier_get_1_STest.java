package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.Supplier;

/**
 * Tests for {@link SealedSupplier#get()}.
 */
public class SealedSupplier_get_1_STest {

    @Test
    public void testGet() {
        // Arrange: create a mock Supplier that returns true
        @SuppressWarnings("unchecked")
        Supplier<Boolean> mockSupplier = (Supplier<Boolean>) Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn(Boolean.TRUE);

        // Act: wrap the mock in a SealedSupplier and invoke get() twice
        @SuppressWarnings("rawtypes")
        SealedSupplier sealed = new SealedSupplier(mockSupplier);
        Object firstCall = sealed.get();
        Object secondCall = sealed.get();

        // Assert: both calls return the expected value
        assertThat(firstCall, Matchers.is(Boolean.TRUE));
        assertThat(secondCall, Matchers.is(Boolean.TRUE));

        // Verify: the underlying supplier was invoked exactly once (caching behavior)
        Mockito.verify(mockSupplier, Mockito.times(1)).get();
    }
}
