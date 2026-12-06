package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SealedSupplier_seal_2_SBTest {

    @Test
    public void testSeal() throws Exception {
        // Arrange: create a fresh SealedSupplier instance
        SealedSupplier<Object> supplier = new SealedSupplier<>();

        // Use reflection to obtain the private 'sealed' field
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);

        // Verify the initial state is not sealed
        assertFalse("Supplier should start unsealed", sealedField.getBoolean(supplier));

        // Act: invoke the method under test
        supplier.seal();

        // Assert: the 'sealed' flag must now be true
        assertTrue("Supplier should be sealed after calling seal()", sealedField.getBoolean(supplier));
    }
}
