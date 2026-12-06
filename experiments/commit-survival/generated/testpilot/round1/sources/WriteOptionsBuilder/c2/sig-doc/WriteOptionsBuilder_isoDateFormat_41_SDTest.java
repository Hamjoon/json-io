package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_41_SDTest {

    @Test
    public void testIsoDateFormat() {
        // Build WriteOptions with ISO date format enabled
        WriteOptions options = WriteOptionsBuilder.builder()
                .isoDateFormat()
                .build();

        // Verify that the internal date format string is the expected ISO pattern
        assertEquals("yyyy-MM-dd", options.getDateFormat());

        // Serialize a known Date (epoch) and verify the JSON output uses the ISO date format
        Date epoch = new Date(0L); // 1970‑01‑01 00:00:00 GMT
        String json = JsonWriter.objectToJson(epoch, options);

        // The JSON representation should be the ISO date string without time component
        assertEquals("\"1970-01-01\"", json);
    }
}
