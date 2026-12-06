package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_32_STest {

    @Test
    public void testWriteEnumSetOldWay() {
        // Build options with the flag set to true and verify via the public accessor
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeEnumSetOldWay(true)
                .build();
        assertTrue("writeEnumSetOldWay should be true when set to true",
                optionsTrue.isWriteEnumSetOldWay());

        // Build options with the flag set to false and verify via the public accessor
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeEnumSetOldWay(false)
                .build();
        assertFalse("writeEnumSetOldWay should be false when set to false",
                optionsFalse.isWriteEnumSetOldWay());
    }
}
