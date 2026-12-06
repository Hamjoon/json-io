package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_dateTimeFormat_44_STest {

    @Test
    public void testDateTimeFormat() {
        // Arrange: create a builder and define a custom date‑time format
        WriteOptionsBuilder builder = WriteOptionsBuilder.with()
                .dateTimeFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the format stored in the options matches the one supplied
        assertEquals("yyyy-MM-dd'T'HH:mm:ss.SSSZ", options.getDateTimeFormat());
    }
}
