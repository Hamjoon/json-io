package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneOffsetWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;

/**
 * Tests for {@link ZoneOffsetWriter#extractString(Object)}.
 */
public class ZoneOffsetWriter_extractString_1_STest {

    @Test
    public void testExtractString() {
        ZoneOffsetWriter writer = new ZoneOffsetWriter();

        // Test a positive offset
        ZoneOffset positive = ZoneOffset.ofHoursMinutes(5, 30);
        String positiveResult = writer.extractString(positive);
        assertEquals("+05:30", positiveResult);

        // Test a negative offset
        ZoneOffset negative = ZoneOffset.ofHoursMinutes(-3, -45);
        String negativeResult = writer.extractString(negative);
        assertEquals("-03:45", negativeResult);

        // Test UTC (zero offset)
        ZoneOffset utc = ZoneOffset.UTC;
        String utcResult = writer.extractString(utc);
        assertEquals("Z", utcResult);
    }

    @Test
    public void testExtractString_NullArgument() {
        ZoneOffsetWriter writer = new ZoneOffsetWriter();
        try {
            writer.extractString(null);
            fail("Expected NullPointerException when passing null to extractString");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
