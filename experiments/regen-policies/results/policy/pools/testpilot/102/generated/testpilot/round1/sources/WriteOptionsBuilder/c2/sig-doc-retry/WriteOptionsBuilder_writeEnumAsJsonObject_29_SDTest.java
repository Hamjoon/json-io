package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_SDTest {

    private static boolean getWriteEnumAsJsonObjectFlag(WriteOptions options) throws Exception {
        Field f = options.getClass().getDeclaredField("writeEnumAsJsonObject");
        f.setAccessible(true);
        return (Boolean) f.get(options);
    }

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // Enabling the option should result in a true flag in the built WriteOptions
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeEnumAsJsonObject(true).build();
        assertTrue("writeEnumAsJsonObject(true) should set the flag to true",
                getWriteEnumAsJsonObjectFlag(optionsTrue));

        // Disabling the option should result in a false flag in the built WriteOptions
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeEnumAsJsonObject(false).build();
        assertFalse("writeEnumAsJsonObject(false) should set the flag to false",
                getWriteEnumAsJsonObjectFlag(optionsFalse));
    }
}
