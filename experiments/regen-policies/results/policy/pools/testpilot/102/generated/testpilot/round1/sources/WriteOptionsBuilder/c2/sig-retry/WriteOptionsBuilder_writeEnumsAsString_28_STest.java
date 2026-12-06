package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_28_STest {

    @Test
    public void testWriteEnumsAsString() {
        // Verify the default behaviour (enum values are not written as strings)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("By default, enums should not be written as strings",
                defaultOptions.writeEnumsAsString());

        // Enable the option and verify that the flag is set in the resulting WriteOptions
        WriteOptions enumStringOptions = new WriteOptionsBuilder()
                .writeEnumsAsString()
                .build();
        assertTrue("writeEnumsAsString() should enable enum‑as‑string serialization",
                enumStringOptions.writeEnumsAsString());
    }
}
