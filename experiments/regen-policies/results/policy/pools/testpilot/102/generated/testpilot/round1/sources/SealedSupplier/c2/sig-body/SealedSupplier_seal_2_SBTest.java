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
        // Arrange: create a SealedSupplier wrapping a simple lambda
        SealedSupplier<String> supplier = new SealedSupplier<>(() -> "value");

        // Verify the initial state (not sealed)
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        assertFalse("Supplier should not be sealed before calling seal()", (boolean) sealedField.get(supplier));

        // Act: seal the supplier
        supplier.seal();

        // Assert: the sealed flag is now true
        assertTrue("Supplier should be sealed after calling seal()", (boolean) sealedField.get(supplier));
    }
}
