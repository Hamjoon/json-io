package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateTimeFormat_42_STest {

    @Test
    public void testIsoDateTimeFormat() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable ISO‑8601 date‑time formatting
        builder.isoDateTimeFormat();
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must contain the ISO date‑time format string
        // The JSON‑IO library defines the ISO format as "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
        String expectedIsoFormat = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
        assertEquals("isoDateTimeFormat() should set the ISO date‑time format",
                     expectedIsoFormat,
                     options.getDateFormatString());

        // Additionally, ensure that the builder returns itself for fluent usage
        WriteOptionsBuilder returned = builder.isoDateTimeFormat();
        assertSame("isoDateTimeFormat() should return the same builder instance for chaining",
                   builder,
                   returned);
    }
}
