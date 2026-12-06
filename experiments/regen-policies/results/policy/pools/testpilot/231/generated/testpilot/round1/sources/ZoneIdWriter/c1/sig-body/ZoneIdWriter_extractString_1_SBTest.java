package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;

public class ZoneIdWriter_extractString_1_SBTest {

    @Test
    public void testExtractString() {
        ZoneIdWriter writer = new ZoneIdWriter();

        // Test a typical region-based ZoneId
        ZoneId nyZone = ZoneId.of("America/New_York");
        String nyResult = writer.extractString(nyZone);
        assertEquals("America/New_York", nyResult);

        // Test a UTC ZoneId
        ZoneId utcZone = ZoneId.of("UTC");
        String utcResult = writer.extractString(utcZone);
        assertEquals("UTC", utcResult);

        // Test a fixed offset ZoneId
        ZoneId offsetZone = ZoneId.of("+02:00");
        String offsetResult = writer.extractString(offsetZone);
        assertEquals("+02:00", offsetResult);
    }
}
