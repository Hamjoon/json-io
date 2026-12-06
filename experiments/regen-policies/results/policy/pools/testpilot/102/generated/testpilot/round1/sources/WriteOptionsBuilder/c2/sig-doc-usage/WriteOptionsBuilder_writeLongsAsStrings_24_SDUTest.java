package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SDUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Build WriteOptions with writeLongsAsStrings set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // Build WriteOptions with writeLongsAsStrings set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        // Use reflection to access the private flag inside WriteOptions
        Field flagField = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);

        boolean flagTrue = (Boolean) flagField.get(optionsTrue);
        boolean flagFalse = (Boolean) flagField.get(optionsFalse);

        // Verify that the flag reflects the value supplied to the builder
        assertTrue("writeLongsAsStrings should be true when set to true", flagTrue);
        assertFalse("writeLongsAsStrings should be false when set to false", flagFalse);
    }
}
