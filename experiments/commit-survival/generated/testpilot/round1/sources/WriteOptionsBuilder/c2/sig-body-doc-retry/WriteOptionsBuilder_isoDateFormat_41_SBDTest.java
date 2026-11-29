package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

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

        // Try to obtain the configured format via a public accessor first.
        String actualFormat = null;
        try {
            Method getter = WriteOptions.class.getMethod("getDateFormat");
            actualFormat = (String) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No public getter – fall back to reflection on the private field.
            Field formatField = findDateFormatField(WriteOptions.class);
            formatField.setAccessible(true);
            actualFormat = (String) formatField.get(options);
        }

        // Assert: the format should be the ISO date format "yyyy-MM-dd"
        assertEquals("yyyy-MM-dd", actualFormat);
    }

    /**
     * Looks for a private field that stores the date‑time format.
     * The Cedar‑software library historically used either "dateTimeFormat" or "dateFormat".
     */
    private static Field findDateFormatField(Class<?> clazz) throws NoSuchFieldException {
        try {
            return clazz.getDeclaredField("dateTimeFormat");
        } catch (NoSuchFieldException e) {
            // try the alternative name used in newer versions
            return clazz.getDeclaredField("dateFormat");
        }
    }
}
