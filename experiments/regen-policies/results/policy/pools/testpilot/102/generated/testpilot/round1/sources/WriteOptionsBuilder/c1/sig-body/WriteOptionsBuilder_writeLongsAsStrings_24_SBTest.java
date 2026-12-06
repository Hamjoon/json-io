package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeLongsAsStrings(boolean)}.
 */
public class WriteOptionsBuilder_writeLongsAsStrings_24_SBTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // Verify that setting the flag to true updates the internal options
        // -----------------------------------------------------------------
        builder.writeLongsAsStrings(true);

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a boolean field named 'writeLongsAsStrings'
        Field flagField = options.getClass().getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(options);

        assertTrue("writeLongsAsStrings should be true after calling writeLongsAsStrings(true)", flagValue);

        // -----------------------------------------------------------------
        // Verify that setting the flag to false updates the internal options
        // -----------------------------------------------------------------
        builder.writeLongsAsStrings(false);
        boolean flagValueAfterReset = (boolean) flagField.get(options);
        assertFalse("writeLongsAsStrings should be false after calling writeLongsAsStrings(false)", flagValueAfterReset);
    }
}
