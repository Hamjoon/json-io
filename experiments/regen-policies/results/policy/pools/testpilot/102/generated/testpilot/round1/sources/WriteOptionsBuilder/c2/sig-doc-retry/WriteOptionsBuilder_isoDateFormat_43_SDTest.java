package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link WriteOptionsBuilder#isoDateFormat()} correctly configures the
 * {@link JsonWriter} to emit dates in ISO‑8601 format.
 */
public class WriteOptionsBuilder_isoDateFormat_43_SDTest {

    @Test
    public void testIsoDateFormat() {
        // Preserve the original default time‑zone so we can restore it after the test.
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Force UTC to make the expected output deterministic.
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Build WriteOptions with ISO date format enabled.
            WriteOptions options = new WriteOptionsBuilder()
                    .isoDateFormat()
                    .build();

            // Serialize a known epoch date (1970‑01‑01T00:00:00.000+0000).
            Date epoch = new Date(0L);
            // JsonWriter.objectToJson has a three‑argument overload in the version used by the tests:
            //   objectToJson(Object value, WriteOptions options, boolean prettyPrint)
            // The third argument disables pretty‑printing.
            String json = JsonWriter.objectToJson(epoch, options, false);

            // The JsonWriter wraps string values in double quotes.
            String expected = "\"1970-01-01T00:00:00.000+0000\"";
            assertEquals("Date should be formatted in ISO‑8601 when isoDateFormat() is used",
                    expected, json);
        } finally {
            // Restore the original default time‑zone.
            TimeZone.setDefault(originalTZ);
        }
    }
}
