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
