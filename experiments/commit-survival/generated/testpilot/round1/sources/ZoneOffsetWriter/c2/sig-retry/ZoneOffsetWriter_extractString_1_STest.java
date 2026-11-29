package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneOffsetWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;

public class ZoneOffsetWriter_extractString_1_STest {

    @Test
    public void testExtractString() {
        ZoneOffsetWriter writer = new ZoneOffsetWriter();

        // Positive offset with minutes
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30);
        assertEquals("+05:30", writer.extractString(offset));

        // UTC (zero offset) should be represented as "Z"
        ZoneOffset utc = ZoneOffset.UTC;
        assertEquals("Z", writer.extractString(utc));

        // Negative offset without minutes
        ZoneOffset negative = ZoneOffset.ofHours(-3);
        assertEquals("-03:00", writer.extractString(negative));
    }

    @Test
    public void testExtractString_NullInput() {
        ZoneOffsetWriter writer = new ZoneOffsetWriter();

        // The current implementation does not accept null and throws NPE.
        // Verify that the expected exception is thrown.
        assertThrows(NullPointerException.class, () -> writer.extractString(null));
    }
}
