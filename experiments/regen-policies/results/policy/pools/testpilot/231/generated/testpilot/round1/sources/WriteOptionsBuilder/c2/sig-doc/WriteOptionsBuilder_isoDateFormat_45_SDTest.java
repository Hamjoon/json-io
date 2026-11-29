package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_45_SDTest {

    @Test
    public void testIsoDateFormat() {
        // Build WriteOptions with ISO date format enabled
        WriteOptionsBuilder builder = new WriteOptionsBuilder().isoDateFormat();
        WriteOptions options = builder.build();

        // Verify that the DateFormat inside the options is a SimpleDateFormat with the expected pattern
        assertNotNull("DateFormat should not be null", options.getDateFormat());
        assertTrue("DateFormat should be a SimpleDateFormat",
                options.getDateFormat() instanceof SimpleDateFormat);
        String pattern = ((SimpleDateFormat) options.getDateFormat()).toPattern();
        assertEquals("yyyy-MM-dd'T'HH:mm:ss.SSSZ", pattern);

        // Serialize a known Date and verify the output uses the ISO format
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00.000+0000
        String json = JsonWriter.objectToJson(epoch, options);

        // The JSON string should contain the ISO representation of the date
        assertTrue("JSON should contain ISO formatted date",
                json.contains("1970-01-01T00:00:00.000+0000"));
    }
}
