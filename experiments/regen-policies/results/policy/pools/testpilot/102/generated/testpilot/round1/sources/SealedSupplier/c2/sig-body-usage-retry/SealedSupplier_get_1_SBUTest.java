package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link SealedSupplier#get()} method.
 */
public class SealedSupplier_get_1_SBUTest {

    @Test
    public void testGet() throws Exception {
        // Create a SealedSupplier instance using the no‑arg constructor.
        // SealedSupplier is not a generic class, so we use the raw type.
        SealedSupplier supplier = new SealedSupplier();

        // The implementation of get() returns the value of the private field named "sealed".
        // Use reflection to set that field to a known value.
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        sealedField.set(supplier, Boolean.TRUE);

        // Verify that get() returns the value we injected.
        Object result = supplier.get();
        assertTrue("SealedSupplier#get() should return the value of the sealed field",
                Boolean.TRUE.equals(result));
    }
}
