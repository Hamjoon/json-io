package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;

public class ZoneIdWriter_extractString_1_STest {

    @Test
    public void testExtractString_WithValidZoneIds() {
        // Arrange: create ZoneId instances with known IDs
        ZoneId zone = ZoneId.of("America/New_York");
        ZoneId utc = ZoneId.of("UTC");

        // Act: invoke the method under test
        ZoneIdWriter writer = new ZoneIdWriter();
        String extractedZone = writer.extractString(zone);
        String extractedUtc = writer.extractString(utc);

        // Assert: the extracted strings should match the ZoneId IDs
        assertEquals("America/New_York", extractedZone);
        assertEquals("UTC", extractedUtc);
    }

    @Test(expected = NullPointerException.class)
    public void testExtractString_WithNullArgument_ShouldThrowNPE() {
        // Arrange
        ZoneIdWriter writer = new ZoneIdWriter();

        // Act: this call is expected to throw NullPointerException
        writer.extractString(null);

        // No Assert needed – the expected exception rule handles verification
    }
}
