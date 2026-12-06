package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_get_1_SBTest {

    @Test
    public void testGet() {
        // Test with a true value
        SealedSupplier<Boolean> trueSupplier = new SealedSupplier<>(Boolean.TRUE);
        assertTrue("SealedSupplier should return true", trueSupplier.get());

        // Test with a false value
        SealedSupplier<Boolean> falseSupplier = new SealedSupplier<>(Boolean.FALSE);
        assertFalse("SealedSupplier should return false", falseSupplier.get());
    }
}
