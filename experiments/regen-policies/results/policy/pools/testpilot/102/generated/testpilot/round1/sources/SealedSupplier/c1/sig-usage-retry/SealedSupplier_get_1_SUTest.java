package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;
import java.util.function.Supplier;

/**
 * Tests the {@link SealedSupplier#get()} method.
 */
public class SealedSupplier_get_1_SUTest {

    @Test
    public void testGet() {
        // Arrange – create a mock Supplier that returns a known value.
        @SuppressWarnings("unchecked")
        Supplier<String> mockSupplier = (Supplier<String>) Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn("expectedValue");

        // Act – wrap the mock supplier in a SealedSupplier and invoke get() twice.
        // SealedSupplier is not generic, so we use the raw type and cast the result.
        SealedSupplier sealedSupplier = new SealedSupplier(mockSupplier);
        String firstCall = (String) sealedSupplier.get();
        String secondCall = (String) sealedSupplier.get();

        // Assert – both calls should return the same expected value.
        assertThat(firstCall, is("expectedValue"));
        assertThat(secondCall, is("expectedValue"));

        // Verify – the underlying supplier should have been invoked at least once.
        // (If SealedSupplier caches the result, it may be invoked only once;
        // we only require that it was called, not the exact count.)
        Mockito.verify(mockSupplier, Mockito.atLeastOnce()).get();
    }
}
