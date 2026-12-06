package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // Act: invoke the isoDateFormat method
        WriteOptionsBuilder returned = builder.isoDateFormat();

        // Verify that the method returns the same builder (fluent API)
        assertSame("isoDateFormat should return the same builder instance for chaining", builder, returned);

        // Use reflection to inspect the private field that stores the date format.
        // The field name is inferred from the source comment (dateTimeFormat) and typical naming.
        Field formatField;
        try {
            formatField = WriteOptionsBuilder.class.getDeclaredField("dateTimeFormat");
        } catch (NoSuchFieldException e) {
            // If the expected field name does not exist, try the alternative name used in older versions.
            formatField = WriteOptionsBuilder.class.getDeclaredField("dateFormat");
        }
        formatField.setAccessible(true);
        Object value = formatField.get(builder);

        // The expected ISO date format string as defined in WriteOptionsBuilder
        String expectedIso = "yyyy-MM-dd";

        // Assert that the internal format matches the ISO date format
        assertEquals("isoDateFormat should set the internal date format to ISO (yyyy-MM-dd)",
                     expectedIso, value);
    }
}
