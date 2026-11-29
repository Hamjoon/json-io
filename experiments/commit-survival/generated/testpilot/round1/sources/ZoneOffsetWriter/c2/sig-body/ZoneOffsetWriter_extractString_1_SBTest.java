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
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30);
        String result = writer.extractString(offset);
        assertEquals("Offset ID should match", offset.getId(), result);

        // Test UTC offset (its ID is "Z")
        ZoneOffset utc = ZoneOffset.UTC;
        assertEquals("UTC offset ID should be \"Z\"", "Z", writer.extractString(utc));

        // Test that a null argument results in a NullPointerException
        try {
            writer.extractString(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
