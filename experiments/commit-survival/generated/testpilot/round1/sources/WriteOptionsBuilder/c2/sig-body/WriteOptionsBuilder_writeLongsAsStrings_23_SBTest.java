package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SBTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Verify that calling writeLongsAsStrings(true) stores true
        // -----------------------------------------------------------------
        builder.writeLongsAsStrings(true);

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'writeLongsAsStrings' field inside the options object
        Field flagField = options.getClass().getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        Object flagValue = flagField.get(options);

        assertTrue("writeLongsAsStrings should be true after calling writeLongsAsStrings(true)",
                Boolean.TRUE.equals(flagValue));

        // -----------------------------------------------------------------
        // 2) Verify that calling writeLongsAsStrings(false) stores false
        // -----------------------------------------------------------------
        builder.writeLongsAsStrings(false);
        // Re‑use the same reflected fields – the underlying options instance is the same
        flagValue = flagField.get(options);

        assertFalse("writeLongsAsStrings should be false after calling writeLongsAsStrings(false)",
                Boolean.TRUE.equals(flagValue));
    }
}
