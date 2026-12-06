package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_get_1_SBTest {

    @Test
    public void testGet() {
        // Test that a SealedSupplier constructed with true returns true
        SealedSupplier trueSupplier = new SealedSupplier(true);
        assertTrue("SealedSupplier should return true when constructed with true", trueSupplier.get());

        // Test that a SealedSupplier constructed with false returns false
        SealedSupplier falseSupplier = new SealedSupplier(false);
        assertFalse("SealedSupplier should return false when constructed with false", falseSupplier.get());
    }
}
