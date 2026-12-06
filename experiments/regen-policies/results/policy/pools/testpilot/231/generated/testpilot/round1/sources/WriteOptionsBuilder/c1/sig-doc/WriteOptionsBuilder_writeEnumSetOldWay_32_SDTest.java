package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_32_SDTest {

    @Test
    public void testWriteEnumSetOldWay() {
        // Verify that enabling the old‑way EnumSet handling is reflected in the built options
        WriteOptions optionsEnabled = WriteOptionsBuilder.builder()
                .writeEnumSetOldWay(true)
                .build();
        assertTrue("writeEnumSetOldWay should be true when set to true", optionsEnabled.isWriteEnumSetOldWay());

        // Verify that disabling the old‑way EnumSet handling is also reflected correctly
        WriteOptions optionsDisabled = WriteOptionsBuilder.builder()
                .writeEnumSetOldWay(false)
                .build();
        assertFalse("writeEnumSetOldWay should be false when set to false", optionsDisabled.isWriteEnumSetOldWay());
    }
}
