package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#writeEnumSetOldWay(boolean)}.
 */
public class WriteOptionsBuilder_writeEnumSetOldWay_32_SDTest {

    /**
     * Verifies that the {@code writeEnumSetOldWay} flag is stored correctly inside the builder.
     * The builder provides a no‑arg {@code writeEnumSetOldWay()} method that returns the current
     * setting, so we can assert the value directly without using reflection.
     */
    @Test
    public void testWriteEnumSetOldWay() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // set the flag to true and verify
        builder.writeEnumSetOldWay(true);
        assertTrue("writeEnumSetOldWay should be true after setting true", builder.writeEnumSetOldWay());

        // set the flag to false and verify
        builder.writeEnumSetOldWay(false);
        assertFalse("writeEnumSetOldWay should be false after setting false", builder.writeEnumSetOldWay());
    }
}
