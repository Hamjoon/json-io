package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeLongsAsStrings(boolean)}.
 */
public class WriteOptionsBuilder_writeLongsAsStrings_24_SBDTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the option
        builder.writeLongsAsStrings(true);

        // Use reflection to obtain the internal WriteOptions instance that the builder holds
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);
        assertNotNull("The internal WriteOptions instance should not be null", writeOptions);

        // Verify that the writeLongsAsStrings flag inside WriteOptions is now true
        Field flagField = writeOptions.getClass().getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);
        boolean flagValue = flagField.getBoolean(writeOptions);
        assertTrue("writeLongsAsStrings should be true after calling writeLongsAsStrings(true)", flagValue);
    }
}
