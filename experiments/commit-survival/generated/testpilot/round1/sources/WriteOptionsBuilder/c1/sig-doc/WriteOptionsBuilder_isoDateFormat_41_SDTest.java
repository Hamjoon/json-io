package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JSONWriter;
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
        String json = JSONWriter.objectToJson(epoch, options);

        // Assert: the JSON output must be the ISO date string "1970-01-01" wrapped in quotes
        assertEquals("\"1970-01-01\"", json);
    }
}
