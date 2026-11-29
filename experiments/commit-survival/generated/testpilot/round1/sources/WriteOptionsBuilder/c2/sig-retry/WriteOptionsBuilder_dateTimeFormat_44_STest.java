package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_dateTimeFormat_44_STest {

    @Test
    public void testDateTimeFormat() {
        // Arrange: create a builder and define a custom date‑time format
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String customFormat = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";

        // Act: invoke the method under test
        WriteOptionsBuilder returned = builder.dateTimeFormat(customFormat);

        // Assert: the method should be fluent (return the same builder)
        assertSame("dateTimeFormat should return the same builder instance", builder, returned);

        // Build the WriteOptions and verify that the format was stored correctly
        WriteOptions options = builder.build();

        // The WriteOptions class provides a getter for the format.
        String actualFormat = options.getDateTimeFormat();

        assertNotNull("dateTimeFormat should not be null", actualFormat);
        assertEquals("The dateTimeFormat should match the value supplied to the builder",
                     customFormat, actualFormat);
    }
}
