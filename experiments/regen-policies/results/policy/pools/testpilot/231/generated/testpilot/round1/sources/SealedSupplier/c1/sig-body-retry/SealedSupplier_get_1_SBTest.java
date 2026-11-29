package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_get_1_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGet() {
        // Supplier that always returns Boolean.TRUE
        SealedSupplier trueSupplier = new SealedSupplier(Boolean.TRUE);
        assertTrue("Expected trueSupplier.get() to return true", (Boolean) trueSupplier.get());

        // Supplier that always returns Boolean.FALSE
        SealedSupplier falseSupplier = new SealedSupplier(Boolean.FALSE);
        assertFalse("Expected falseSupplier.get() to return false", (Boolean) falseSupplier.get());

        // Verify that repeated calls return the same instance (sealed value)
        Boolean firstCall = (Boolean) trueSupplier.get();
        Boolean secondCall = (Boolean) trueSupplier.get();
        assertSame("Repeated calls should return the same sealed instance", firstCall, secondCall);
    }
}
