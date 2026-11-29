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
        // Arrange
        ZoneIdWriter writer = new ZoneIdWriter();

        ZoneId utc = ZoneId.of("UTC");
        ZoneId newYork = ZoneId.of("America/New_York");
        ZoneId offset = ZoneId.of("+02:00");

        // Act & Assert
        assertEquals("UTC", writer.extractString(utc));
        assertEquals("America/New_York", writer.extractString(newYork));
        assertEquals("+02:00", writer.extractString(offset));
    }

    @Test(expected = NullPointerException.class)
    public void testExtractStringWithNull() {
        // The current implementation throws NPE for null input.
        new ZoneIdWriter().extractString(null);
    }
}
