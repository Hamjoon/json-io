package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link SealedSupplier#seal()} method.
 */
public class SealedSupplier_seal_2_SBTest {

    @Test
    public void testSeal() throws Exception {
        // Create a concrete instance of the abstract SealedSupplier (raw type, as it is not generic)
        SealedSupplier supplier = new SealedSupplier() {
            // Implement the abstract get() method; return a dummy value.
            public Object get() {
                return "dummy";
            }
        };

        // Verify the initial state of the private 'sealed' field (should be false)
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        assertFalse("Sealed flag should be false before calling seal()", sealedField.getBoolean(supplier));

        // Invoke the method under test
        supplier.seal();

        // Verify that the 'sealed' field is now true
        assertTrue("Sealed flag should be true after calling seal()", sealedField.getBoolean(supplier));
    }
}
