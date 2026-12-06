package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeLongsAsStrings(boolean)}.
 */
public class WriteOptionsBuilder_writeLongsAsStrings_26_SBDTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ---- Test setting to true ----
        builder.writeLongsAsStrings(true);

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Options object should not be null after setting writeLongsAsStrings", options);

        // Access the private 'writeLongsAsStrings' flag inside the options object
        Field flagField = options.getClass().getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(options);
        assertTrue("writeLongsAsStrings should be true after calling writeLongsAsStrings(true)", flagValue);

        // ---- Test setting to false ----
        builder.writeLongsAsStrings(false);
        // Re‑use the same reflected fields (they are still accessible)
        boolean flagValueFalse = (boolean) flagField.get(options);
        assertFalse("writeLongsAsStrings should be false after calling writeLongsAsStrings(false)", flagValueFalse);
    }
}
