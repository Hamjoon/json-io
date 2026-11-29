package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class ZoneIdWriter_extractString_1_STest {

    @Test
    public void testExtractString() {
        ZoneIdWriter writer = new ZoneIdWriter();

        // Standard ZoneId
        ZoneId zone = ZoneId.of("America/New_York");
        String zoneResult = writer.extractString(zone);
        assertEquals("America/New_York", zoneResult);

        // ZoneOffset (subclass of ZoneId)
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30);
        String offsetResult = writer.extractString(offset);
        assertEquals(offset.getId(), offsetResult);
    }

    @Test(expected = NullPointerException.class)
    public void testExtractString_Null() {
        ZoneIdWriter writer = new ZoneIdWriter();
        // The current implementation throws NPE for null input, so we assert that behavior.
        writer.extractString(null);
    }
}
