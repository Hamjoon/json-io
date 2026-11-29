package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_SDTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // ----- case 1: enable writing enums as JSON objects -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeEnumAsJsonObject(true).build();

        // Verify the internal flag is true (use reflection to avoid depending on a getter)
        Field flagFieldTrue = optionsTrue.getClass().getDeclaredField("writeEnumAsJsonObject");
        flagFieldTrue.setAccessible(true);
        Object flagValueTrue = flagFieldTrue.get(optionsTrue);
        assertTrue("writeEnumAsJsonObject should be true when enabled", (Boolean) flagValueTrue);

        // ----- case 2: disable writing enums as JSON objects -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeEnumAsJsonObject(false).build();

        // Verify the internal flag is false
        Field flagFieldFalse = optionsFalse.getClass().getDeclaredField("writeEnumAsJsonObject");
        flagFieldFalse.setAccessible(true);
        Object flagValueFalse = flagFieldFalse.get(optionsFalse);
        assertFalse("writeEnumAsJsonObject should be false when disabled", (Boolean) flagValueFalse);
    }
}
