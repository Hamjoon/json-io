package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_STest {

    @Test
    public void testLongDateFormat() {
        // Build a default options instance (no explicit date format)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        // The default date format should be null (or empty) – we only care that it is not the long format
        assertTrue(defaultOptions.getDateFormat() == null || defaultOptions.getDateFormat().isEmpty());

        // Build an options instance with the longDateFormat flag enabled
        WriteOptions longDateOptions = new WriteOptionsBuilder()
                .longDateFormat()
                .build();

        // The longDateFormat method should set the date format to the expected ISO‑8601 pattern
        String expectedLongPattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        assertEquals("longDateFormat() should configure the ISO‑8601 long date pattern",
                expectedLongPattern,
                longDateOptions.getDateFormat());
    }
}
