package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link SealedSupplier#get()} method.
 *
 * The {@code SealedSupplier} class contains a private {@code Boolean sealed}
 * field that is returned by {@code get()}.  Because the field is private and
 * there is no public mutator, the test uses reflection to set the field to
 * known values and then verifies that {@code get()} returns those values.
 */
public class SealedSupplier_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create an instance using the public no‑arg constructor.
        SealedSupplier supplier = new SealedSupplier();

        // Obtain the private 'sealed' field via reflection.
        Field sealedField = SealedSupplier.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);

        // First scenario: set the field to Boolean.FALSE and verify get() returns false.
        sealedField.set(supplier, Boolean.FALSE);
        assertEquals("get() should return false when sealed is false", Boolean.FALSE, supplier.get());

        // Second scenario: set the field to Boolean.TRUE and verify get() returns true.
        sealedField.set(supplier, Boolean.TRUE);
        assertEquals("get() should return true when sealed is true", Boolean.TRUE, supplier.get());
    }
}
