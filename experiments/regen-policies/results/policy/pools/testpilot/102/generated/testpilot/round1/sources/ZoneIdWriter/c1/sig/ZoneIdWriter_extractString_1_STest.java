package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;

/**
 * Tests for {@link ZoneIdWriter#extractString(Object)}.
 */
public class ZoneIdWriter_extractString_1_STest {

    @Test
    public void testExtractString() {
        // Arrange: create a ZoneIdWriter and a few ZoneId instances
        ZoneIdWriter writer = new ZoneIdWriter();

        ZoneId utc = ZoneId.of("UTC");
        ZoneId newYork = ZoneId.of("America/New_York");
        ZoneId offset = ZoneId.of("+02:00");

        // Act: extract the string representation from each ZoneId
        String utcString = writer.extractString(utc);
        String newYorkString = writer.extractString(newYork);
        String offsetString = writer.extractString(offset);

        // Assert: the extracted strings must match the ZoneId IDs
        assertEquals("UTC", utcString);
        assertEquals("America/New_York", newYorkString);
        assertEquals("+02:00", offsetString);

        // Also verify that a null argument yields null (defensive behaviour)
        assertNull(writer.extractString(null));
    }
}
