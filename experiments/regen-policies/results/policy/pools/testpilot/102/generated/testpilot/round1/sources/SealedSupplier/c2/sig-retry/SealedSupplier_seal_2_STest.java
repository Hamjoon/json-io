package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

public class SealedSupplier_seal_2_STest {

    @Test
    public void testSeal() {
        // Create a SealedSupplier with an initial supplier
        Supplier<String> first = () -> "first";
        // SealedSupplier is not generic, so we use the raw type
        SealedSupplier sealed = new SealedSupplier(first);

        // Verify that we can replace the underlying supplier before sealing
        Supplier<String> second = () -> "second";
        sealed.set(second);
        assertEquals("second", (String) sealed.get());

        // Seal the supplier
        sealed.seal();

        // After sealing, the current value should still be returned
        assertEquals("second", (String) sealed.get());

        // Attempting to replace the supplier after sealing must fail
        try {
            sealed.set(() -> "third");
            fail("Expected IllegalStateException when setting a supplier after seal()");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
