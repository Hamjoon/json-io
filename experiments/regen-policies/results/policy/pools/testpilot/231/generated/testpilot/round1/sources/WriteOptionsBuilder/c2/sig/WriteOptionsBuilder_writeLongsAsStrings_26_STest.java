package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_26_STest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Create a new builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Set the flag to true and verify via reflection
        builder.writeLongsAsStrings(true);
        Field flagField = WriteOptionsBuilder.class.getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        assertTrue("writeLongsAsStrings should be true after setting true", (Boolean) flagField.get(builder));

        // Set the flag to false and verify again
        builder.writeLongsAsStrings(false);
        assertFalse("writeLongsAsStrings should be false after setting false", (Boolean) flagField.get(builder));
    }
}
