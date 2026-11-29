package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;

public class ZoneIdWriter_extractString_1_SBTest {

    @Test
    public void testExtractString() {
        ZoneIdWriter writer = new ZoneIdWriter();

        // Standard region-based ZoneId
        ZoneId nyZone = ZoneId.of("America/New_York");
        String nyResult = writer.extractString(nyZone);
        assertEquals("America/New_York", nyResult);

        // UTC zone (offset based)
        ZoneId utcZone = ZoneId.of("Z");
        String utcResult = writer.extractString(utcZone);
        assertEquals("Z", utcResult);

        // Null handling – should throw NullPointerException
        try {
            writer.extractString(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
