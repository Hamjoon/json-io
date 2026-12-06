package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.function.Supplier;

/**
 * Tests for {@link SealedSupplier#get()}.
 */
public class SealedSupplier_get_1_SUTest {

    @Test
    public void testGet() {
        // Create a SealedSupplier that returns a known value.
        SealedSupplier<String> supplier = new SealedSupplier<>(new Supplier<String>() {
            @Override
            public String get() {
                return "expectedValue";
            }
        });

        // Verify that get() returns the expected value on the first call.
        assertEquals("expectedValue", supplier.get());

        // Verify that subsequent calls also return the same value.
        assertEquals("expectedValue", supplier.get());

        // Also verify that a lambda‑based supplier works as expected.
        SealedSupplier<Integer> lambdaSupplier = new SealedSupplier<>(() -> 123);
        assertEquals(Integer.valueOf(123), lambdaSupplier.get());
    }
}
