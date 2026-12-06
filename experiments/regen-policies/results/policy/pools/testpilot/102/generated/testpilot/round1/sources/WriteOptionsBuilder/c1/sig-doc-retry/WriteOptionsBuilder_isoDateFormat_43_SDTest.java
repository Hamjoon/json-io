package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JSONWriter;
import com.cedarsoftware.util.io.WriteOptions;
import com.cedarsoftware.util.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Date;
import java.util.TimeZone;
import java.text.SimpleDateFormat;

/**
 * Tests that {@link WriteOptionsBuilder#isoDateFormat()} correctly switches the
 * date serialization format to the ISO 8601 style.
 */
public class WriteOptionsBuilder_isoDateFormat_43_SDTest {

    @Test
    public void testIsoDateFormat() {
        // Arrange: a known instant (epoch) in UTC
        Date epoch = new Date(0L);
        SimpleDateFormat isoFormatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
        isoFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        String expectedIso = isoFormatter.format(epoch); // e.g. "1970-01-01T00:00:00.000+0000"

        // Act: build WriteOptions with ISO date format enabled and serialize the date
        WriteOptions options = WriteOptionsBuilder.builder()
                                                  .isoDateFormat()
                                                  .build();
        String json = JSONWriter.objectToJson(epoch, options);

        // Assert: the JSON string should contain the ISO formatted date (quoted)
        assertThat(json, Matchers.startsWith("\""));
        assertThat(json, Matchers.endsWith("\""));
        // Strip the surrounding quotes for easier comparison
        String inner = json.substring(1, json.length() - 1);
        assertEquals(expectedIso, inner);
    }
}
