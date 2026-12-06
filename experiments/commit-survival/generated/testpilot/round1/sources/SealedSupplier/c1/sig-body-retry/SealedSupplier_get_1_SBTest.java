package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_get_1_SBTest {

    @Test
    public void testGet() {
        // Test with a true value
        SealedSupplier trueSupplier = new SealedSupplier(Boolean.TRUE);
        assertTrue("SealedSupplier should return true", (Boolean) trueSupplier.get());

        // Test with a false value
        SealedSupplier falseSupplier = new SealedSupplier(Boolean.FALSE);
        assertFalse("SealedSupplier should return false", (Boolean) falseSupplier.get());

        // Verify that the returned instance is the same as the sealed value
        Boolean result = (Boolean) trueSupplier.get();
        assertSame("Returned Boolean should be the same instance as the sealed value",
                Boolean.TRUE, result);
    }
}
