package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;

public class ZoneIdWriter_extractString_1_STest {

    @Test
    public void testExtractString() {
        // Arrange: create a ZoneId instance with a known ID
        ZoneId zone = ZoneId.of("America/New_York");

        // Act: invoke the method under test
        ZoneIdWriter writer = new ZoneIdWriter();
        String extracted = writer.extractString(zone);

        // Assert: the extracted string should match the ZoneId's ID
        assertEquals("America/New_York", extracted);

        // Additional sanity checks within the same test method
        // Null handling – the writer should return null when given null (expected behavior)
        assertNull(writer.extractString(null));

        // Verify that a different ZoneId yields its own ID string
        ZoneId utc = ZoneId.of("UTC");
        assertEquals("UTC", writer.extractString(utc));
    }
}
