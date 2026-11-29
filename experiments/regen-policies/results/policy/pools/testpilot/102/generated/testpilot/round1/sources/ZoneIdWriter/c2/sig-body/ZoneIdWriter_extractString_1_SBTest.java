package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ZoneIdWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import org.mockito.Mockito;

/**
 * Tests for {@link ZoneIdWriter#extractString(Object)}.
 */
public class ZoneIdWriter_extractString_1_SBTest {

    @Test
    public void testExtractString() {
        ZoneIdWriter writer = new ZoneIdWriter();

        // Real ZoneId – should return its ID string
        ZoneId realZone = ZoneId.of("America/New_York");
        String realResult = writer.extractString(realZone);
        assertEquals("America/New_York", realResult);

        // Mocked ZoneId – verify that the writer uses getId()
        ZoneId mockZone = Mockito.mock(ZoneId.class);
        Mockito.when(mockZone.getId()).thenReturn("Mock/Zone");
        String mockResult = writer.extractString(mockZone);
        assertEquals("Mock/Zone", mockResult);

        // Passing an object that is not a ZoneId should result in a ClassCastException
        try {
            writer.extractString("not a zone");
            fail("Expected ClassCastException when passing a non‑ZoneId object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
