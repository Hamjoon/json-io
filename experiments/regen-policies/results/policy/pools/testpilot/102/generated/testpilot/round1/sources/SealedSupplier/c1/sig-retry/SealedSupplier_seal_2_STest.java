package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_seal_2_STest {

    @Test
    public void testSeal() {
        // Create a SealedSupplier (non‑generic)
        SealedSupplier supplier = new SealedSupplier();

        // Before sealing we can set a value and retrieve it
        supplier.set("initial");
        assertEquals("initial", supplier.get());

        // Seal the supplier
        supplier.seal();

        // After sealing the previously set value must still be returned
        assertEquals("initial", supplier.get());

        // Attempting to change the value after sealing should throw an IllegalStateException
        try {
            supplier.set("newValue");
            fail("Expected IllegalStateException when setting a value on a sealed supplier");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Sealing again should be a no‑op and must not throw an exception
        supplier.seal(); // should not throw
    }
}
