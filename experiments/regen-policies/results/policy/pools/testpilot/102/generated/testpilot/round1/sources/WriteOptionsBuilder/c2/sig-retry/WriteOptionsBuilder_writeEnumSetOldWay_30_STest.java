package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_STest {

    @Test
    public void testWriteEnumSetOldWay() {
        // Enabling the old‑way handling should result in a true flag
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeEnumSetOldWay(true)
                .build();

        assertTrue("writeEnumSetOldWay should be true when set to true",
                optionsTrue.isWriteEnumSetOldWay());

        // Disabling the old‑way handling should result in a false flag
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeEnumSetOldWay(false)
                .build();

        assertFalse("writeEnumSetOldWay should be false when set to false",
                optionsFalse.isWriteEnumSetOldWay());
    }
}
