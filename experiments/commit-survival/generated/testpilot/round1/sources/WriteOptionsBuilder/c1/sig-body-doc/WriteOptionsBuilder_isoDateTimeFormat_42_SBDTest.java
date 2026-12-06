package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code isoDateTimeFormat()} method of {@link WriteOptionsBuilder}.
 * The method should set the internal date‑time format to the ISO constant
 * {@code WriteOptionsBuilder.ISO_DATE_TIME_FORMAT}.
 */
public class WriteOptionsBuilder_isoDateTimeFormat_42_SBDTest {

    @Test
    public void testIsoDateTimeFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.isoDateTimeFormat();

        // Assert: the private field that stores the format must equal the ISO constant
        // The field name used by WriteOptionsBuilder is "dateTimeFormat". If the
        // implementation changes, the test will fail, which is appropriate for
        // verifying this specific behaviour.
        Field formatField = WriteOptionsBuilder.class.getDeclaredField("dateTimeFormat");
        formatField.setAccessible(true);
        Object actual = formatField.get(builder);

        // The ISO constant is public static final, so we can read it directly.
        String expected = (String) WriteOptionsBuilder.class
                .getDeclaredField("ISO_DATE_TIME_FORMAT")
                .get(null);

        assertEquals("isoDateTimeFormat() should set the date‑time format to the ISO constant",
                expected, actual);
    }
}
