package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_41_SBDTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the isoDateFormat shortcut
        builder.isoDateFormat();

        // Build the WriteOptions instance that holds the configured format
        WriteOptions options = builder.build();

        // Use reflection to read the private field that stores the date‑time format
        Field formatField = WriteOptions.class.getDeclaredField("dateTimeFormat");
        formatField.setAccessible(true);
        String actualFormat = (String) formatField.get(options);

        // Assert: the format should be the ISO date format "yyyy-MM-dd"
        assertEquals("yyyy-MM-dd", actualFormat);
    }
}
