package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_41_STest {

    @Test
    public void testIsoDateFormat() {
        // Build a WriteOptions instance using the isoDateFormat shortcut
        WriteOptions options = WriteOptionsBuilder.builder()
                .isoDateFormat()
                .build();

        // The isoDateFormat() method should enable ISO‑8601 handling
        assertTrue("ISO‑8601 flag should be enabled", options.isUseIso8601Dates());

        // It should also set the default ISO‑8601 date pattern
        String expectedPattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
        assertEquals("Date format pattern should be the ISO‑8601 default", expectedPattern, options.getDateFormat());
    }
}
