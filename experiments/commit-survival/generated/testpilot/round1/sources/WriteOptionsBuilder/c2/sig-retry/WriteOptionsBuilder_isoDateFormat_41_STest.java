package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_41_STest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Create a fresh builder and invoke isoDateFormat()
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.isoDateFormat();

        // Verify fluent API – the same instance is returned
        assertSame("isoDateFormat() should return the same builder instance", builder, returned);

        // Build the WriteOptions instance – the date format is stored there, not directly in the builder.
        WriteOptions options = builder.build();

        // The WriteOptions class stores the date format in a (private) field named "dateFormat".
        Field dateFormatField = WriteOptions.class.getDeclaredField("dateFormat");
        dateFormatField.setAccessible(true);
        Object value = dateFormatField.get(options);

        assertNotNull("dateFormat field should be set after isoDateFormat()", value);
        assertTrue("dateFormat field should be a String", value instanceof String);

        String pattern = (String) value;

        // Basic sanity checks – the pattern should contain the typical ISO components.
        assertTrue("ISO pattern should contain year component", pattern.contains("yyyy"));
        assertTrue("ISO pattern should contain month component", pattern.contains("MM"));
        assertTrue("ISO pattern should contain day component", pattern.contains("dd"));
        assertTrue("ISO pattern should contain hour component", pattern.contains("HH"));
        assertTrue("ISO pattern should contain minute component", pattern.contains("mm"));
        assertTrue("ISO pattern should contain second component", pattern.contains("ss"));
    }
}
