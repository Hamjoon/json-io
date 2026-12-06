package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_41_STest {

    @Test
    public void testIsoDateFormat() {
        // Build a WriteOptions instance using the isoDateFormat shortcut.
        // In the version of json‑io used for this test the builder is instantiated
        // via its public constructor rather than a static builder() method.
        WriteOptions options = new WriteOptionsBuilder()
                .isoDateFormat()
                .build();

        // The isoDateFormat() method should enable ISO‑8601 handling.
        // The flag is exposed as a public field in this version of WriteOptions.
        assertTrue("ISO‑8601 flag should be enabled", options.useIso8601Dates);

        // It should also set the default ISO‑8601 date pattern.
        // The pattern is stored in a public field called dateFormat.
        String expectedPattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
        assertEquals("Date format pattern should be the ISO‑8601 default",
                     expectedPattern, options.dateFormat);
    }
}
