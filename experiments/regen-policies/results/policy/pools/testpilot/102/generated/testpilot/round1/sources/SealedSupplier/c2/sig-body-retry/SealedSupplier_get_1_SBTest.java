package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_get_1_SBTest {

    @Test
    public void testGet() {
        // Test with a true value
        SealedSupplier trueSupplier = new SealedSupplier(Boolean.TRUE);
        assertEquals("SealedSupplier should return Boolean.TRUE", Boolean.TRUE, trueSupplier.get());

        // Test with a false value
        SealedSupplier falseSupplier = new SealedSupplier(Boolean.FALSE);
        assertEquals("SealedSupplier should return Boolean.FALSE", Boolean.FALSE, falseSupplier.get());
    }
}
