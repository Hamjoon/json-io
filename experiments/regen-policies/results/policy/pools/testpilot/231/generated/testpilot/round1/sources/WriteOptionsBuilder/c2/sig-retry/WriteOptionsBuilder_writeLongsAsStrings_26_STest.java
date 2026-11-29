package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_26_STest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Create a new builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Set the flag to true and verify via reflection on the built WriteOptions
        builder.writeLongsAsStrings(true);
        WriteOptions options = builder.build();

        Field flagField = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        assertTrue("writeLongsAsStrings should be true after setting true",
                (Boolean) flagField.get(options));

        // Set the flag to false and verify again
        builder.writeLongsAsStrings(false);
        options = builder.build();
        assertFalse("writeLongsAsStrings should be false after setting false",
                (Boolean) flagField.get(options));
    }
}
