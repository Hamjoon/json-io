package com.cedarsoftware.io;

import com.cedarsoftware.util.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.WriteOptions;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_41_SDTest {

    @Test
    public void testIsoDateFormat() {
        // Arrange: a known date (epoch start) and a builder configured for ISO date format
        java.util.Date epoch = new java.util.Date(0L);
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder().isoDateFormat();

        // Act: serialize the date using the builder's options
        WriteOptions options = builder.build();
        String json = JsonWriter.objectToJson(epoch, options);

        // Assert: the JSON output must be the ISO date string "1970-01-01" wrapped in quotes
        assertEquals("\"1970-01-01\"", json);
    }
}
