package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealedSupplier_get_1_SBTest {

    @Test
    public void testGet() {
        // Create a SealedSupplier with no arguments, then set the supplied value.
        SealedSupplier<Boolean> trueSupplier = new SealedSupplier<>();
        trueSupplier.set(true);
        assertTrue("SealedSupplier should return true after being set to true", trueSupplier.get());

        // Create another SealedSupplier and set it to false.
        SealedSupplier<Boolean> falseSupplier = new SealedSupplier<>();
        falseSupplier.set(false);
        assertFalse("SealedSupplier should return false after being set to false", falseSupplier.get());
    }
}
