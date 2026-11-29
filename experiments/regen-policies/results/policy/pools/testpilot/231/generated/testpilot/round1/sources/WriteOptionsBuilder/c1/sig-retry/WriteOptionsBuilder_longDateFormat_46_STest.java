package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_STest {

    @Test
    public void testLongDateFormat() {
        // Build a default options instance (no explicit date format)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();

        // Serialize a known date with the default options
        String jsonDefault = JsonWriter.objectToJson(new Date(0L), defaultOptions);
        // The default format should NOT be the ISO‑8601 long pattern
        assertFalse("Default options should not use the long ISO‑8601 date format",
                jsonDefault.contains("1970-01-01T00:00:00.000+0000"));

        // Build an options instance with the longDateFormat flag enabled
        WriteOptions longDateOptions = new WriteOptionsBuilder()
                .longDateFormat()
                .build();

        // Serialize the same date with the long‑date options
        String jsonLong = JsonWriter.objectToJson(new Date(0L), longDateOptions);
        // The longDateFormat method should configure the ISO‑8601 long date pattern
        String expectedLongPattern = "1970-01-01T00:00:00.000+0000";
        assertTrue("longDateFormat() should configure the ISO‑8601 long date pattern",
                jsonLong.contains(expectedLongPattern));
    }
}
