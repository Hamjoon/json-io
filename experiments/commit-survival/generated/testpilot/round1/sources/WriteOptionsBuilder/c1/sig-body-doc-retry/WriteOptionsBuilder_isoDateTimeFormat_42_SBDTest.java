package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.lang.reflect.Field;

/**
 * Tests that {@link WriteOptionsBuilder#isoDateTimeFormat()} configures the builder
 * to format date‑time values using the ISO pattern defined by
 * {@code WriteOptionsBuilder.ISO_DATE_TIME_FORMAT}.
 */
public class WriteOptionsBuilder_isoDateTimeFormat_42_SBDTest {

    @Test
    public void testIsoDateTimeFormat() throws Exception {
        // Arrange – create a fresh builder and enable ISO date‑time formatting
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.isoDateTimeFormat();

        // Retrieve the ISO pattern that the builder should be using
        Field isoField = WriteOptionsBuilder.class.getDeclaredField("ISO_DATE_TIME_FORMAT");
        isoField.setAccessible(true);
        String isoPattern = (String) isoField.get(null);
        DateTimeFormatter isoFormatter = DateTimeFormatter.ofPattern(isoPattern);

        // A known LocalDateTime value to serialize
        LocalDateTime sample = LocalDateTime.of(2020, 1, 2, 3, 4, 5, 0);
        String expected = sample.format(isoFormatter);

        // Act – serialize the LocalDateTime using the configured builder
        String json = JsonWriter.objectToJson(sample, builder);

        // The JSON output is a quoted string (e.g. "\"2020-01-02T03:04:05\"").
        // Strip the surrounding quotes to obtain the raw formatted value.
        String actual = json.replaceAll("^\"|\"$", "");

        // Assert – the formatted value must match the ISO pattern
        assertEquals(
                "isoDateTimeFormat() should cause dates to be formatted using the ISO pattern",
                expected,
                actual
        );
    }
}
