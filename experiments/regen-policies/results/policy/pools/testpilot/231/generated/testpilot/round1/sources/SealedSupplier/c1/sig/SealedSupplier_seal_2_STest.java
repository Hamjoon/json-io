package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_seal_2_STest {

    @Test
    public void testSeal() {
        // Create a SealedSupplier for String values
        SealedSupplier<String> supplier = new SealedSupplier<>();

        // Before sealing we can set a value and retrieve it
        supplier.set("initial");
        assertEquals("initial", supplier.get());

        // Seal the supplier
        supplier.seal();

        // After sealing, the value should remain unchanged
        assertEquals("initial", supplier.get());

        // Attempting to set a new value after sealing should throw IllegalStateException
        try {
            supplier.set("newValue");
            fail("Expected IllegalStateException when setting a value after seal()");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Sealing again should be a no‑op and not throw an exception
        supplier.seal();
        assertEquals("initial", supplier.get());
    }
}
