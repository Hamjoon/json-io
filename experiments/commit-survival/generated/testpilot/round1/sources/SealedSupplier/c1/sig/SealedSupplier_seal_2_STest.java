package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_seal_2_STest {

    @Test
    public void testSeal() {
        // Create a SealedSupplier for String values
        SealedSupplier<String> supplier = new SealedSupplier<>();

        // Set an initial value before sealing
        supplier.set("initial");

        // Verify the value is correctly stored
        assertEquals("initial", supplier.get());

        // Seal the supplier
        supplier.seal();

        // After sealing, the stored value must remain unchanged
        assertEquals("initial", supplier.get());

        // Subsequent calls to seal should be harmless (no exception)
        supplier.seal();

        // Attempting to modify the supplier after it has been sealed must throw IllegalStateException
        try {
            supplier.set("new value");
            fail("Expected IllegalStateException when setting a value after seal()");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
