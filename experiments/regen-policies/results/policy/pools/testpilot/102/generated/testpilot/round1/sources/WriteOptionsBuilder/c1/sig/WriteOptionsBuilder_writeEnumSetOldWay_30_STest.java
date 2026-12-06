package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_STest {

    @Test
    public void testWriteEnumSetOldWay() {
        // Verify that enabling the old‑way EnumSet handling results in the flag being true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeEnumSetOldWay(true)
                .build();
        assertTrue("writeEnumSetOldWay(true) should set the flag to true",
                optionsTrue.isWriteEnumSetOldWay());

        // Verify that disabling the old‑way EnumSet handling results in the flag being false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeEnumSetOldWay(false)
                .build();
        assertFalse("writeEnumSetOldWay(false) should set the flag to false",
                optionsFalse.isWriteEnumSetOldWay());
    }
}
