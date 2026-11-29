package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SDTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // The flag that controls whether longs are written as strings lives
        // inside the WriteOptions object that the builder holds internally.
        // We therefore need to reach into the builder, obtain the private
        // WriteOptions instance, and then inspect its "writeLongsAsStrings"
        // field.
        // -----------------------------------------------------------------

        // 1️⃣  Get the private "options" field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null", writeOptions);

        // 2️⃣  Get the private "writeLongsAsStrings" flag from the WriteOptions class
        Field flagField = writeOptions.getClass().getDeclaredField("writeLongsAsStrings");
        flagField.setAccessible(true);

        // Enable writing longs as strings and verify the internal flag is true
        builder.writeLongsAsStrings(true);
        assertTrue("writeLongsAsStrings should be true after enabling it",
                (Boolean) flagField.get(writeOptions));

        // Disable writing longs as strings and verify the internal flag is false
        builder.writeLongsAsStrings(false);
        assertFalse("writeLongsAsStrings should be false after disabling it",
                (Boolean) flagField.get(writeOptions));
    }
}
