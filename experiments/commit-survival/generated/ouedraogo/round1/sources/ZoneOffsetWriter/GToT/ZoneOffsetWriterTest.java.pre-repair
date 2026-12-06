package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import java.time.ZoneOffset;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ZoneOffsetWriterTest {

    /*** 1. Public method extracted from ZoneOffsetWriter ***/
    // public String extractString(Object o)

    private final ZoneOffsetWriter writer = new ZoneOffsetWriter();

    /*** 2. Basic functionality tests ***/

    @Test
    public void extractString_returnsIdForUtc() {
        ZoneOffset utc = ZoneOffset.UTC;               // "Z"
        String result = writer.extractString(utc);
        assertEquals("Z", result);
    }

    @Test
    public void extractString_returnsIdForPositiveOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 0); // "+02:00"
        String result = writer.extractString(offset);
        assertEquals("+02:00", result);
    }

    @Test
    public void extractString_returnsIdForNegativeOffsetWithMinutes() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-5, -30); // "-05:30"
        String result = writer.extractString(offset);
        assertEquals("-05:30", result);
    }

    @Test
    public void extractString_returnsIdForMaximumPositiveOffset() {
        ZoneOffset maxPos = ZoneOffset.ofHoursMinutes(18, 0); // "+18:00"
        String result = writer.extractString(maxPos);
        assertEquals("+18:00", result);
    }

    @Test
    public void extractString_returnsIdForMaximumNegativeOffset() {
        ZoneOffset maxNeg = ZoneOffset.ofHoursMinutes(-18, 0); // "-18:00"
        String result = writer.extractString(maxNeg);
        assertEquals("-18:00", result);
    }

    /*** 3. Edge‑case / exception handling tests ***/

    @Test(expected = NullPointerException.class)
    public void extractString_nullArgument_throwsNullPointerException() {
        writer.extractString(null);
    }

    @Test(expected = ClassCastException.class)
    public void extractString_wrongType_throwsClassCastException() {
        writer.extractString("not a ZoneOffset");
    }

    /*** 4. Inheritance / type‑safety checks ***/

    @Test
    public void writer_isInstanceOfPrimitiveUtf8StringWriter() {
        assertTrue(writer instanceof Writers.PrimitiveUtf8StringWriter);
    }

    @Test
    public void extractString_preservesZoneOffsetIdUsingMatcher() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(3, 45); // "+03:45"
        String result = writer.extractString(offset);
        assertThat(result, is(offset.getId()));
    }
}
