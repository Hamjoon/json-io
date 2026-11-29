package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SDTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Enable writing longs as strings and verify the internal flag is true
        builder.writeLongsAsStrings(true);
        Field flagField = WriteOptionsBuilder.class.getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        assertTrue("writeLongsAsStrings should be true after enabling it", (Boolean) flagField.get(builder));

        // Disable writing longs as strings and verify the internal flag is false
        builder.writeLongsAsStrings(false);
        assertFalse("writeLongsAsStrings should be false after disabling it", (Boolean) flagField.get(builder));
    }
}
