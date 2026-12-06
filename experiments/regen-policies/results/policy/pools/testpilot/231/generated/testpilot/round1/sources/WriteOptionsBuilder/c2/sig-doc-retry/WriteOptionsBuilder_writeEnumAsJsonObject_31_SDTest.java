package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_31_SDTest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Test that enabling the option results in a WriteOptions instance with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeEnumAsJsonObject(true).build();
        assertTrue("writeEnumAsJsonObject(true) should set the flag to true",
                optionsTrue.getWriteEnumAsJsonObject());

        // Test that disabling the option results in a WriteOptions instance with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeEnumAsJsonObject(false).build();
        assertFalse("writeEnumAsJsonObject(false) should set the flag to false",
                optionsFalse.getWriteEnumAsJsonObject());
    }
}
