package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_SDTest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Test that enabling the option results in a true flag in the built WriteOptions
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder();
        WriteOptions optionsTrue = builderTrue.writeEnumAsJsonObject(true).build();
        assertTrue("writeEnumAsJsonObject(true) should set the flag to true", optionsTrue.isWriteEnumAsJsonObject());

        // Test that disabling the option results in a false flag in the built WriteOptions
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder();
        WriteOptions optionsFalse = builderFalse.writeEnumAsJsonObject(false).build();
        assertFalse("writeEnumAsJsonObject(false) should set the flag to false", optionsFalse.isWriteEnumAsJsonObject());
    }
}
