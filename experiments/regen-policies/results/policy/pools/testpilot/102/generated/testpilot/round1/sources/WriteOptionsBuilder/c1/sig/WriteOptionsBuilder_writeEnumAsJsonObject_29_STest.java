package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_STest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Test with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumAsJsonObject(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("writeEnumAsJsonObject(true) should enable the option", optionsTrue.isWriteEnumAsJsonObject());

        // Test with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumAsJsonObject(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("writeEnumAsJsonObject(false) should disable the option", optionsFalse.isWriteEnumAsJsonObject());
    }
}
