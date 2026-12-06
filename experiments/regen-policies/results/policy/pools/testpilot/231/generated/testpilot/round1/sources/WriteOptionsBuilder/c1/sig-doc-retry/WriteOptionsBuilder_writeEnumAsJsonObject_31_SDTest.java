package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_31_SDTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // Obtain a fresh builder instance using the public constructor
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Set the option to true and verify the internal flag
        builder.writeEnumAsJsonObject(true);
        Field flagField = WriteOptionsBuilder.class.getDeclaredField("writeEnumAsJsonObject");
        flagField.setAccessible(true);
        assertTrue("writeEnumAsJsonObject should be true after setting true",
                (Boolean) flagField.get(builder));

        // Set the option to false and verify the internal flag again
        builder.writeEnumAsJsonObject(false);
        assertFalse("writeEnumAsJsonObject should be false after setting false",
                (Boolean) flagField.get(builder));
    }
}
