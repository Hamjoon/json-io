package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_32_STest {

    @Test
    public void testWriteEnumSetOldWay() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Verify the default (no explicit call) – should be false
        WriteOptions defaultOptions = builder.build();
        assertFalse("Default writeEnumSetOldWay should be false", defaultOptions.isWriteEnumSetOldWay());

        // Set the flag to true and verify
        WriteOptions trueOptions = builder.writeEnumSetOldWay(true).build();
        assertTrue("writeEnumSetOldWay(true) should enable the flag", trueOptions.isWriteEnumSetOldWay());

        // Set the flag to false and verify
        WriteOptions falseOptions = builder.writeEnumSetOldWay(false).build();
        assertFalse("writeEnumSetOldWay(false) should disable the flag", falseOptions.isWriteEnumSetOldWay());
    }
}
