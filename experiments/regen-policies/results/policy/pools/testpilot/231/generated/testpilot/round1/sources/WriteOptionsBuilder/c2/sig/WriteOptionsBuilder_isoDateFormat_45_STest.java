package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Date;

/**
 * Tests that {@link WriteOptionsBuilder#isoDateFormat()} correctly configures the
 * {@link WriteOptions} to emit dates in ISO‑8601 format.
 */
public class WriteOptionsBuilder_isoDateFormat_45_STest {

    @Test
    public void testIsoDateFormat() {
        // Arrange – a known epoch date
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00.000Z

        // Act – serialize with default options (no ISO format)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        String defaultJson = JsonWriter.objectToJson(epoch, defaultOptions);

        // Act – serialize with isoDateFormat enabled
        WriteOptions isoOptions = new WriteOptionsBuilder()
                                      .isoDateFormat()
                                      .build();
        String isoJson = JsonWriter.objectToJson(epoch, isoOptions);

        // Assert – default JSON should NOT contain the ISO‑8601 representation
        assertThat("Default serialization should not use ISO‑8601 format",
                defaultJson, Matchers.not(Matchers.containsString("1970-01-01T00:00:00.000Z")));

        // Assert – ISO‑enabled JSON must contain the exact ISO‑8601 string
        assertThat("ISO‑date format should be applied when isoDateFormat() is used",
                isoJson, Matchers.containsString("1970-01-01T00:00:00.000Z"));
    }
}
