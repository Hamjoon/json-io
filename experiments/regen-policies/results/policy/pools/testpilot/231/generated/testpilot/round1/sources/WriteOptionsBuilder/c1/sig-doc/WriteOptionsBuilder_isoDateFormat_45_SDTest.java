package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link WriteOptionsBuilder#isoDateFormat()}.
 */
public class WriteOptionsBuilder_isoDateFormat_45_SDTest {

    @Test
    public void testIsoDateFormat() {
        // Preserve the original default time‑zone and force UTC for deterministic output
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // A date with zero milliseconds (the epoch) – ISO format should omit the fractional part
            Date epoch = new Date(0L);

            // Serialize with default options (no ISO date format)
            WriteOptions defaultOpts = WriteOptionsBuilder.builder().build();
            String defaultJson = JsonWriter.objectToJson(epoch, defaultOpts);

            // Serialize with ISO date format enabled
            WriteOptions isoOpts = WriteOptionsBuilder.builder()
                                                      .isoDateFormat()
                                                      .build();
            String isoJson = JsonWriter.objectToJson(epoch, isoOpts);

            // Basic sanity checks
            assertNotNull("Default JSON should not be null", defaultJson);
            assertNotNull("ISO JSON should not be null", isoJson);

            // The default format does **not** contain the ISO 'T' separator
            assertFalse("Default JSON should not contain ISO separator 'T'",
                        defaultJson.contains("T"));

            // The ISO format **must** contain the 'T' separator
            assertTrue("ISO JSON should contain ISO separator 'T'",
                       isoJson.contains("T"));

            // When milliseconds are zero the ISO format must omit the fractional part
            assertFalse("ISO JSON should omit milliseconds when they are zero",
                        isoJson.contains(".000"));

            // Verify the timezone offset is present and ends with +0000 (UTC)
            assertThat("ISO JSON should end with the UTC offset",
                       isoJson, Matchers.endsWith("+0000\""));
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
