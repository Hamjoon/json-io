package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link SealedSupplier#seal()} method.
 */
public class SealedSupplier_seal_2_SBTest {

    @Test
    public void testSeal() throws Exception {
        // Create a concrete instance of the abstract SealedSupplier
        SealedSupplier<String> supplier = new SealedSupplier<String>() {
            @Override
            public String get() {
                return "dummy";
            }
        };

        // Pre‑condition: the supplier should not be sealed
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        assertFalse("Supplier should start unsealed", (boolean) sealedField.get(supplier));

        // Invoke the method under test
        supplier.seal();

        // Post‑condition: the sealed flag must be true
        assertTrue("Supplier should be sealed after calling seal()", (boolean) sealedField.get(supplier));
    }
}
