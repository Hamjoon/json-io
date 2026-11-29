package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link WriteOptionsBuilder#longDateFormat()} configures the writer to output
 * {@code java.util.Date} values as a long representing the number of seconds since the epoch.
 */
public class WriteOptionsBuilder_longDateFormat_44_SBDTest {

    @Test
    public void testLongDateFormat() {
        // Arrange: a known date (milliseconds since epoch)
        Date date = new Date(1620000000000L); // 2021‑05‑03T00:00:00Z

        // Act: build WriteOptions with longDateFormat enabled and serialize the date
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.longDateFormat();
        WriteOptions options = builder.build();

        String json = JsonWriter.objectToJson(date, options);

        // Assert: the JSON output is the epoch seconds (no surrounding quotes)
        String expected = String.valueOf(date.getTime() / 1000);
        assertEquals(expected, json);
    }
}
