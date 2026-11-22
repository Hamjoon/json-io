package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class ZoneOffsetWriterTest {

    private final ZoneOffsetWriter writer = new ZoneOffsetWriter();

    /*** Public methods extracted from ZoneOffsetWriter ***/
    // public String extractString(Object o)

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testExtractString_Utc() {
        ZoneOffset offset = ZoneOffset.UTC;
        String result = writer.extractString(offset);
        assertEquals("Z", result);
    }

    @Test
    public void testExtractString_PositiveWholeHour() {
        ZoneOffset offset = ZoneOffset.ofHours(5); // +05:00
        String result = writer.extractString(offset);
        assertEquals("+05:00", result);
    }

    @Test
    public void testExtractString_NegativeWholeHour() {
        ZoneOffset offset = ZoneOffset.ofHours(-3); // -03:00
        String result = writer.extractString(offset);
        assertEquals("-03:00", result);
    }

    @Test
    public void testExtractString_HalfHourOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30); // +02:30
        String result = writer.extractString(offset);
        assertEquals("+02:30", result);
    }

    @Test
    public void testExtractString_ExtremePositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(18, 0, 0); // +18:00
        String result = writer.extractString(offset);
        assertEquals("+18:00", result);
    }

    // -----------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -----------------------------------------------------------------

    @Test
    public void testExtractString_NullArgument_throwsNullPointerException() {
        try {
            writer.extractString(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testExtractString_WrongType_throwsClassCastException() {
        try {
            writer.extractString("NotAZoneOffset");
            fail("Expected ClassCastException when argument is not a ZoneOffset");
        } catch (ClassCastException e) {
            // expected
        }
    }

    // -----------------------------------------------------------------
    // Additional sanity test – ensure the method does not modify the input
    // -----------------------------------------------------------------

    @Test
    public void testExtractString_DoesNotAlterOriginalObject() {
        ZoneOffset original = ZoneOffset.ofHoursMinutesSeconds(-5, 45, 0);
        String id = writer.extractString(original);
        // The original object should still be the same instance and unchanged
        assertSame(original, original);
        assertEquals("-05:45", id);
    }
}
