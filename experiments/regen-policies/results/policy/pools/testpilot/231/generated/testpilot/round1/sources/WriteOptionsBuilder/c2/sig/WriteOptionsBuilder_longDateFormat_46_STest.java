package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_STest {

    @Test
    public void testLongDateFormat() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke longDateFormat()
        WriteOptionsBuilder returned = builder.longDateFormat();

        // Assert: the builder returns itself for fluent chaining
        assertSame("longDateFormat should return the same builder instance for chaining", builder, returned);

        // Build the WriteOptions and verify the date format is the expected long format
        WriteOptions options = builder.build();

        // The long date format used by JSON‑IO is ISO‑8601 with milliseconds and timezone offset
        String expectedLongDateFormat = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        assertEquals("The longDateFormat should set the date format to the expected ISO‑8601 pattern",
                     expectedLongDateFormat, options.getDateFormat());
    }
}
