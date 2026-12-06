package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SBUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Build options with writeLongsAsStrings set to true
        WriteOptions optsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // Build options with writeLongsAsStrings set to false
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        // Use reflection to read the private flag from WriteOptions
        Field flagField = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);

        boolean flagTrue = (Boolean) flagField.get(optsTrue);
        boolean flagFalse = (Boolean) flagField.get(optsFalse);

        assertTrue("writeLongsAsStrings should be true when set to true", flagTrue);
        assertFalse("writeLongsAsStrings should be false when set to false", flagFalse);
    }
}
