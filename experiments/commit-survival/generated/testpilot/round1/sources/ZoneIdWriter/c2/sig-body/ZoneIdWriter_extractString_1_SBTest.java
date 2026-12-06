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

        // Act: invoke the method under test
        ZoneIdWriter writer = new ZoneIdWriter();
        String result = writer.extractString(zone);

        // Assert: the returned string should be exactly the ZoneId's ID
        assertEquals("America/New_York", result);
        // Also verify that the result matches zone.getId() for completeness
        assertEquals(zone.getId(), result);
    }
}
