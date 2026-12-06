package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SDUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Build options with writeLongsAsStrings set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // Verify the internal flag is true
        Field flagField = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        boolean flagValueTrue = (Boolean) flagField.get(optionsTrue);
        assertTrue("writeLongsAsStrings should be true when set to true", flagValueTrue);

        // Build options with writeLongsAsStrings set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        // Verify the internal flag is false
        boolean flagValueFalse = (Boolean) flagField.get(optionsFalse);
        assertFalse("writeLongsAsStrings should be false when set to false", flagValueFalse);
    }
}
