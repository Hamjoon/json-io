package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;

public class ZoneIdWriter_extractString_1_SBTest {

    @Test
    public void testExtractString() {
        // Arrange: create a ZoneId instance with a known ID
        ZoneId zone = ZoneId.of("America/New_York");
        ZoneIdWriter writer = new ZoneIdWriter();

        // Act: extract the string representation
        String result = writer.extractString(zone);

        // Assert: the extracted string matches the ZoneId's ID
        assertEquals("America/New_York", result);

        // Additional sanity check: another ZoneId
        ZoneId utc = ZoneId.of("UTC");
        assertEquals("UTC", writer.extractString(utc));

        // Verify that passing null throws a NullPointerException
        try {
            writer.extractString(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
