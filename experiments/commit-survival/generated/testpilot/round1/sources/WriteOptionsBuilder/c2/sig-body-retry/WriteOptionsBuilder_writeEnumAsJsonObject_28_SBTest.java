package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_28_SBTest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Test with writeEnumAsJsonObject = true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeEnumAsJsonObject(true).build();

        // The flag that controls enum handling should be true
        assertTrue("enumAsJsonObject should be true when writeEnumAsJsonObject(true) is called",
                optionsTrue.enumAsJsonObject);
        // No custom writer is supplied – the default is null
        assertNull("enumWriter should be null when enumAsJsonObject is enabled",
                optionsTrue.enumWriter);

        // Test with writeEnumAsJsonObject = false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeEnumAsJsonObject(false).build();

        // The flag should now be false
        assertFalse("enumAsJsonObject should be false when writeEnumAsJsonObject(false) is called",
                optionsFalse.enumAsJsonObject);
        // Still no custom writer – the default remains null
        assertNull("enumWriter should be null when enumAsJsonObject is disabled",
                optionsFalse.enumWriter);
    }
}
