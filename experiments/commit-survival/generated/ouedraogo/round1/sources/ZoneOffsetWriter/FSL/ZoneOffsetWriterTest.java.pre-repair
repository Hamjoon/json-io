package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class ZoneOffsetWriterTest {

    private final ZoneOffsetWriter writer = new ZoneOffsetWriter();

    @Test
    public void testExtractString_Utc() {
        ZoneOffset utc = ZoneOffset.UTC;
        String id = writer.extractString(utc);
        assertEquals("Z", id);
    }

    @Test
    public void testExtractString_PositiveWholeHours() {
        ZoneOffset plusTwo = ZoneOffset.ofHours(2);
        assertEquals("+02:00", writer.extractString(plusTwo));

        ZoneOffset plusFive = ZoneOffset.ofHours(5);
        assertEquals("+05:00", writer.extractString(plusFive));
    }

    @Test
    public void testExtractString_NegativeWholeHours() {
        ZoneOffset minusThree = ZoneOffset.ofHours(-3);
        assertEquals("-03:00", writer.extractString(minusThree));

        ZoneOffset minusEight = ZoneOffset.ofHours(-8);
        assertEquals("-08:00", writer.extractString(minusEight));
    }

    @Test
    public void testExtractString_WithMinutes() {
        ZoneOffset plusOneThirty = ZoneOffset.ofHoursMinutes(1, 30);
        assertEquals("+01:30", writer.extractString(plusOneThirty));

        ZoneOffset minusFourFifteen = ZoneOffset.ofHoursMinutes(-4, -15);
        assertEquals("-04:15", writer.extractString(minusFourFifteen));

        ZoneOffset plusZeroFortyFive = ZoneOffset.ofHoursMinutes(0, 45);
        assertEquals("+00:45", writer.extractString(plusZeroFortyFive));
    }

    @Test
    public void testExtractString_FromStringFactory() {
        ZoneOffset fromString = ZoneOffset.of("+09:45");
        assertEquals("+09:45", writer.extractString(fromString));

        ZoneOffset fromStringNeg = ZoneOffset.of("-02:20");
        assertEquals("-02:20", writer.extractString(fromStringNeg));
    }

    @Test
    public void testExtractString_NullArgumentThrowsNPE() {
        try {
            writer.extractString(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testExtractString_WrongTypeThrowsClassCastException() {
        try {
            writer.extractString("not a ZoneOffset");
            fail("Expected ClassCastException when passing a non‑ZoneOffset object");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
