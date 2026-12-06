package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class ZoneOffsetWriterTest {

    private final ZoneOffsetWriter writer = new ZoneOffsetWriter();

    /**
     * Verify that {@code extractString} returns the exact ID of a UTC ZoneOffset.
     */
    @Test
    public void testExtractString_Utc() {
        ZoneOffset utc = ZoneOffset.UTC; // ID = "Z"
        String result = writer.extractString(utc);
        assertEquals("Z", result);
    }

    /**
     * Verify that positive hour offsets are correctly converted to their string IDs.
     */
    @Test
    public void testExtractString_PositiveHourOffsets() {
        ZoneOffset plusOne = ZoneOffset.ofHours(1);          // "+01:00"
        ZoneOffset plusTwoThirty = ZoneOffset.ofHoursMinutes(2, 30); // "+02:30"
        ZoneOffset plusFourFifteen = ZoneOffset.ofHoursMinutesSeconds(4, 15, 0); // "+04:15"

        assertEquals("+01:00", writer.extractString(plusOne));
        assertEquals("+02:30", writer.extractString(plusTwoThirty));
        assertEquals("+04:15", writer.extractString(plusFourFifteen));
    }

    /**
     * Verify that negative hour offsets are correctly converted to their string IDs.
     */
    @Test
    public void testExtractString_NegativeHourOffsets() {
        ZoneOffset minusOne = ZoneOffset.ofHours(-1);          // "-01:00"
        ZoneOffset minusThreeFortyFive = ZoneOffset.ofHoursMinutes(-3, -45); // "-03:45"
        ZoneOffset minusFiveThirty = ZoneOffset.ofHoursMinutesSeconds(-5, -30, 0); // "-05:30"

        assertEquals("-01:00", writer.extractString(minusOne));
        assertEquals("-03:45", writer.extractString(minusThreeFortyFive));
        assertEquals("-05:30", writer.extractString(minusFiveThirty));
    }

    /**
     * Verify that offsets with zero minutes/seconds are still formatted with the full
     * hour‑minute pattern (e.g., "+02:00").
     */
    @Test
    public void testExtractString_ZeroMinutesSeconds() {
        ZoneOffset plusTwo = ZoneOffset.ofHours(2); // "+02:00"
        ZoneOffset minusSeven = ZoneOffset.ofHours(-7); // "-07:00"

        assertEquals("+02:00", writer.extractString(plusTwo));
        assertEquals("-07:00", writer.extractString(minusSeven));
    }

    /**
     * Ensure that passing {@code null} results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testExtractString_NullArgument() {
        writer.extractString(null);
    }

    /**
     * Ensure that passing an object that is not a {@link ZoneOffset} results in a
     * {@link ClassCastException}. The method signature accepts {@code Object},
     * but the implementation casts it to {@code ZoneOffset} without checking.
     */
    @Test(expected = ClassCastException.class)
    public void testExtractString_WrongType() {
        writer.extractString("NotAZoneOffset");
    }

    /**
     * Verify that the method returns the same string as {@link ZoneOffset#getId()}
     * for a range of randomly selected offsets.
     */
    @Test
    public void testExtractString_MatchZoneOffsetGetId() {
        ZoneOffset[] offsets = new ZoneOffset[]{
                ZoneOffset.ofTotalSeconds(0),                 // "Z"
                ZoneOffset.ofTotalSeconds(3600),              // "+01:00"
                ZoneOffset.ofTotalSeconds(-7200),             // "-02:00"
                ZoneOffset.ofHoursMinutes(5, 45),            // "+05:45"
                ZoneOffset.ofHoursMinutes(-9, -15),           // "-09:15"
                ZoneOffset.ofHoursMinutesSeconds(12, 0, 0),   // "+12:00"
                ZoneOffset.ofHoursMinutesSeconds(-12, 0, 0)   // "-12:00"
        };

        for (ZoneOffset offset : offsets) {
            assertEquals(offset.getId(), writer.extractString(offset));
        }
    }
}
