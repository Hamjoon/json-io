package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_28_STest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Verify that enabling the flag results in a true setting
        WriteOptions enabled = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(true)
                .build();
        assertTrue("writeEnumAsJsonObject(true) should enable the flag", enabled.getWriteEnumAsJsonObject());

        // Verify that disabling the flag results in a false setting
        WriteOptions disabled = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(false)
                .build();
        assertFalse("writeEnumAsJsonObject(false) should disable the flag", disabled.getWriteEnumAsJsonObject());
    }
}
