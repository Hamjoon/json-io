package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_43_STest {

    @Test
    public void testIsoDateFormat() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act – enable ISO‑8601 date formatting
        builder.isoDateFormat();
        WriteOptions options = builder.build();

        // Assert – the date format string is the ISO‑8601 pattern used by the library
        assertEquals("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", options.getDateFormat());

        // Assert – the flag that tells the writer to use ISO‑8601 dates is turned on
        assertTrue("ISO‑8601 flag should be true after isoDateFormat()", options.isUseIso8601Dates());
    }
}
