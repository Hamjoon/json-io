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
        // Arrange: create a ZoneId instance and the writer under test
        ZoneId zone = ZoneId.of("Europe/Paris");
        ZoneIdWriter writer = new ZoneIdWriter();

        // Act: extract the string representation
        String extracted = writer.extractString(zone);

        // Assert: the extracted string must be the zone's ID
        assertEquals("Europe/Paris", extracted);
    }
}
