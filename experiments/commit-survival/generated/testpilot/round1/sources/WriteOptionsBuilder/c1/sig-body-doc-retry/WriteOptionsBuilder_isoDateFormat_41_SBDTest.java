package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#isoDateFormat()}.
 */
public class WriteOptionsBuilder_isoDateFormat_41_SBDTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange: create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the isoDateFormat method (fluent API)
        WriteOptionsBuilder returned = builder.isoDateFormat();

        // Verify that the method returns the same builder for chaining
        assertSame("isoDateFormat should return the same builder instance for chaining",
                builder, returned);

        // Build the WriteOptions instance so we can inspect the resulting configuration
        WriteOptions options = builder.build();

        // The field that stores the date format lives inside WriteOptions.
        // Its name may vary between library versions, so we try the known possibilities.
        Field formatField;
        try {
            formatField = WriteOptions.class.getDeclaredField("dateFormat");
        } catch (NoSuchFieldException e) {
            // Fallback to the alternative name used in older versions
            formatField = WriteOptions.class.getDeclaredField("dateTimeFormat");
        }
        formatField.setAccessible(true);
        Object value = formatField.get(options);

        // The expected ISO date format string as defined by isoDateFormat()
        String expectedIso = "yyyy-MM-dd";

        // Assert that the internal format matches the ISO date format
        assertEquals("isoDateFormat should set the internal date format to ISO (yyyy-MM-dd)",
                expectedIso, value);
    }
}
