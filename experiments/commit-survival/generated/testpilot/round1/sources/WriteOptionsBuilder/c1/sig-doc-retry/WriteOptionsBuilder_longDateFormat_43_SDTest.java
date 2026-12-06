package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_43_SDTest {

    @Test
    public void testLongDateFormat() {
        // Arrange: a known date (including milliseconds) so we can calculate the expected seconds value.
        Date sampleDate = new Date(1609459200123L); // 2021‑01‑01 00:00:00.123 UTC

        // Act: build WriteOptions with longDateFormat enabled and serialize the date.
        WriteOptions options = new WriteOptionsBuilder()
                .longDateFormat()
                .build();

        // JsonWriter in the current version exposes the method `toJson(Object, WriteOptions)`.
        String json = JsonWriter.toJson(sampleDate, options);

        // Assert: the JSON output should be a plain number representing seconds since epoch.
        long expectedSeconds = sampleDate.getTime() / 1000L;
        assertEquals("The JSON output should be the epoch seconds as a plain number",
                String.valueOf(expectedSeconds), json);
    }
}
