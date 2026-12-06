package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneOffsetWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;

public class ZoneOffsetWriter_extractString_1_SBTest {

    @Test
    public void testExtractString() {
        ZoneOffsetWriter writer = new ZoneOffsetWriter();

        // Test a non‑UTC offset
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 30, 0); // +05:30
        String result = writer.extractString(offset);
        assertEquals("+05:30", result);

        // Test the UTC offset, which should be represented by "Z"
        ZoneOffset utc = ZoneOffset.UTC;
        assertEquals("Z", writer.extractString(utc));
    }
}
