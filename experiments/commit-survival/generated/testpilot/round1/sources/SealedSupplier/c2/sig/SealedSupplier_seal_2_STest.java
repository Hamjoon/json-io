package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_seal_2_STest {

    @Test
    public void testSeal() {
        // Arrange: create a SealedSupplier and set an initial value
        SealedSupplier<String> supplier = new SealedSupplier<>();
        supplier.set("initial");

        // Act & Assert: before sealing, get returns the value and set works
        assertEquals("initial", supplier.get());
        supplier.set("changed");
        assertEquals("changed", supplier.get());

        // Seal the supplier
        supplier.seal();

        // After sealing, get should still return the last set value
        assertEquals("changed", supplier.get());

        // After sealing, any further attempt to set should throw IllegalStateException
        try {
            supplier.set("shouldFail");
            fail("Expected IllegalStateException when setting after seal");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Sealing again should be a no‑op and not throw
        supplier.seal(); // should not throw
        // Verify that the value is still unchanged
        assertEquals("changed", supplier.get());
    }
}
