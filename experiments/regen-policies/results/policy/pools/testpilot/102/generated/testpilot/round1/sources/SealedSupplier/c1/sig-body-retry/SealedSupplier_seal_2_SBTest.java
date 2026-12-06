package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.function.Supplier;

public class SealedSupplier_seal_2_SBTest {

    @Test
    public void testSeal() throws Exception {
        // Arrange: create a SealedSupplier with a simple lambda
        Supplier<String> delegate = () -> "value";
        // SealedSupplier is not a generic class, so use the raw type
        SealedSupplier sealedSupplier = new SealedSupplier(delegate);

        // Use reflection to obtain the private 'sealed' field
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);

        // Pre‑condition: the supplier should not be sealed yet
        assertFalse("Supplier should start unsealed", sealedField.getBoolean(sealedSupplier));

        // Act: seal the supplier
        sealedSupplier.seal();

        // Post‑condition: the sealed flag must now be true
        assertTrue("Supplier should be sealed after calling seal()", sealedField.getBoolean(sealedSupplier));
    }
}
