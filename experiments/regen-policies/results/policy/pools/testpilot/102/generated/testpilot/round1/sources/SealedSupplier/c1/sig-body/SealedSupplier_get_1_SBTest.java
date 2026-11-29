package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link SealedSupplier#get()} method.
 */
public class SealedSupplier_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a SealedSupplier instance using the no‑arg constructor.
        // The class is generic, but we can use the raw type for the test.
        SealedSupplier supplier = new SealedSupplier();

        // Use reflection to set the private 'sealed' field to a known value.
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        sealedField.set(supplier, Boolean.TRUE);

        // Invoke get() and verify that it returns the value we injected.
        Boolean result = supplier.get();
        assertEquals("SealedSupplier#get() should return the value stored in the sealed field",
                     Boolean.TRUE, result);
    }
}
