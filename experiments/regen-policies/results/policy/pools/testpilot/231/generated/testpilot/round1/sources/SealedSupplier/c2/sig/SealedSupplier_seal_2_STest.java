package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SealedSupplier#seal()}.
 */
public class SealedSupplier_seal_2_STest {

    @Test
    public void testSeal() throws Exception {
        // Arrange: create a SealedSupplier that supplies a simple string.
        SealedSupplier<String> supplier = new SealedSupplier<>(() -> "expected");

        // Verify the internal 'sealed' flag is initially false.
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        assertFalse("Supplier should not be sealed before calling seal()", (Boolean) sealedField.get(supplier));

        // Act: seal the supplier.
        supplier.seal();

        // Assert: the internal 'sealed' flag is now true.
        assertTrue("Supplier should be sealed after calling seal()", (Boolean) sealedField.get(supplier));

        // The supplier should still return the original value after being sealed.
        assertEquals("expected", supplier.get());
    }
}
