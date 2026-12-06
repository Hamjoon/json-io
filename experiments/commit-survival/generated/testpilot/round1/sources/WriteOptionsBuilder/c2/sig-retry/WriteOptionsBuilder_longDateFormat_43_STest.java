package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@code longDateFormat()} method of {@link WriteOptionsBuilder}.
 * The method should configure the builder to use the string value {@code "long"}
 * for the internal date‑format setting.
 */
public class WriteOptionsBuilder_longDateFormat_43_STest {

    @Test
    public void testLongDateFormat() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        builder.longDateFormat();

        // Build the {@link WriteOptions} instance so we can inspect the configured value
        WriteOptions options = builder.build();

        // Assert – the date format must now be "long"
        // Prefer the public accessor if it exists; otherwise fall back to reflection.
        String dateFormat;
        try {
            // json‑io’s WriteOptions provides a getter for the date format
            dateFormat = options.getDateFormat();
        } catch (Throwable t) {
            // Defensive fallback – access the private field directly
            try {
                java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("dateFormat");
                field.setAccessible(true);
                dateFormat = (String) field.get(options);
            } catch (Exception e) {
                throw new AssertionError("Unable to retrieve date format from WriteOptions", e);
            }
        }

        assertEquals("The longDateFormat() method should set the date format to \"long\"",
                     "long", dateFormat);
    }
}
