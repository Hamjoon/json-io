package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test that verifies the {@link SealedSupplier#seal()} method correctly
 * flips the internal {@code sealed} flag from {@code false} to {@code true}.
 *
 * The original test used a generic type argument on {@code SealedSupplier},
 * but the class in this project is not generic, which caused compilation
 * failures. The test has been updated to use the raw type.
 */
public class SealedSupplier_seal_2_SBTest {

    @Test
    public void testSeal() throws Exception {
        // Arrange: create a SealedSupplier with a simple lambda that returns a String
        SealedSupplier supplier = new SealedSupplier(() -> "value");

        // Use reflection to access the private 'sealed' field
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);

        // Pre‑condition: the supplier should not be sealed yet
        assertFalse("Supplier should start unsealed", (Boolean) sealedField.get(supplier));

        // Act: seal the supplier
        supplier.seal();

        // Assert: the 'sealed' flag must now be true
        assertTrue("Supplier should be sealed after calling seal()", (Boolean) sealedField.get(supplier));
    }
}
