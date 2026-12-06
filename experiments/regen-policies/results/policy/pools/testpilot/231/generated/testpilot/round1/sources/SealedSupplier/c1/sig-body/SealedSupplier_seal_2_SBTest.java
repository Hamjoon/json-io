package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SealedSupplier_seal_2_SBTest {

    @Test
    public void testSeal() throws Exception {
        // Arrange: create a SealedSupplier with a simple lambda
        SealedSupplier<String> supplier = new SealedSupplier<>(() -> "value");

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
