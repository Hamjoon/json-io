package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_get_1_SBTest {

    @Test
    public void testGet() {
        // Supplier that always returns Boolean.TRUE
        SealedSupplier<Boolean> trueSupplier = new SealedSupplier<>(Boolean.TRUE);
        assertTrue("Expected trueSupplier.get() to return true", trueSupplier.get());

        // Supplier that always returns Boolean.FALSE
        SealedSupplier<Boolean> falseSupplier = new SealedSupplier<>(Boolean.FALSE);
        assertFalse("Expected falseSupplier.get() to return false", falseSupplier.get());

        // Verify that repeated calls return the same instance (sealed value)
        Boolean firstCall = trueSupplier.get();
        Boolean secondCall = trueSupplier.get();
        assertSame("Repeated calls should return the same sealed instance", firstCall, secondCall);
    }
}
