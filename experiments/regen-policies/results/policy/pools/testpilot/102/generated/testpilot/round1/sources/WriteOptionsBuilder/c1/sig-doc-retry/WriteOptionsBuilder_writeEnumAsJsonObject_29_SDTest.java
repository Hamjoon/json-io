package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_SDTest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // ----- case 1: enable writing enums as JSON objects -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeEnumAsJsonObject(true).build();

        // Verify the internal flag is true using the public accessor (if present)
        // The WriteOptions class exposes the flag via isWriteEnumAsJsonObject()
        // If the method name differs, adjust accordingly.
        assertTrue("writeEnumAsJsonObject should be true when enabled",
                optionsTrue.isWriteEnumAsJsonObject());

        // ----- case 2: disable writing enums as JSON objects -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeEnumAsJsonObject(false).build();

        // Verify the internal flag is false using the public accessor
        assertFalse("writeEnumAsJsonObject should be false when disabled",
                optionsFalse.isWriteEnumAsJsonObject());
    }
}
