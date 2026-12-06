package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import java.io.IOException;
import java.io.StringWriter;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ZoneIdWriterTest {

    /*** ----------------------------------------------------------------------
     *  Public methods of ZoneIdWriter (including inherited ones)
     *  ----------------------------------------------------------------------
     *  1. public String extractString(Object o)
     *     – Overrides Writers.PrimitiveUtf8StringWriter.extractString(Object)
     *
     *  2. public void writePrimitiveForm(Object o, Writer output,
     *                                    WriterContext writerContext) throws IOException
     *     – Inherited from Writers.PrimitiveUtf8StringWriter (not overridden)
     * ---------------------------------------------------------------------- ***/

    // ----------------------------------------------------------------------
    //  Basic functionality tests for extractString(...)
    // ----------------------------------------------------------------------
    @Test
    public void testExtractString_WithUtcZoneId_ReturnsUtcId() {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId utc = ZoneId.of("UTC");
        String result = writer.extractString(utc);
        assertEquals("UTC", result);
    }

    @Test
    public void testExtractString_WithRegionZoneId_ReturnsRegionId() {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId newYork = ZoneId.of("America/New_York");
        String result = writer.extractString(newYork);
        assertEquals("America/New_York", result);
    }

    @Test
    public void testExtractString_WithOffsetZoneId_ReturnsOffsetId() {
        ZoneIdWriter writer = new ZoneIdWriter();
        // Create a ZoneId that represents a fixed offset of +02:00
        ZoneId offset = ZoneId.ofOffset("UTC", ZoneOffset.ofHours(2));
        String result = writer.extractString(offset);
        // The ID of a ZoneOffset is its ISO-8601 representation, e.g. "+02:00"
        assertEquals("+02:00", result);
    }

    // ----------------------------------------------------------------------
    //  Edge‑case / exception tests for extractString(...)
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testExtractString_NullArgument_ThrowsNullPointerException() {
        ZoneIdWriter writer = new ZoneIdWriter();
        writer.extractString(null);   // should NPE because of cast to ZoneId
    }

    @Test
    public void testExtractString_WrongObjectType_ThrowsClassCastException() {
        ZoneIdWriter writer = new ZoneIdWriter();
        Object notAZoneId = "I am not a ZoneId";
        try {
            writer.extractString(notAZoneId);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException e) {
            // Verify that the exception message mentions ZoneId (implementation detail)
            assertThat(e.getMessage(), containsString("java.time.ZoneId"));
        }
    }

    // ----------------------------------------------------------------------
    //  Basic sanity test for the inherited writePrimitiveForm(...) method.
    //  The method is not overridden in ZoneIdWriter, but we can still verify
    //  that it does not throw an unexpected exception when given a valid
    //  ZoneId and a simple Writer implementation.
    // ----------------------------------------------------------------------
    @Test
    public void testWritePrimitiveForm_WithValidZoneId_DoesNotThrow() throws IOException {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId zone = ZoneId.of("Europe/Paris");
        StringWriter out = new StringWriter();
        WriterContext ctx = new WriterContext(); // assume a no‑arg constructor exists

        // The method is defined in the superclass; we only assert that it completes.
        writer.writePrimitiveForm(zone, out, ctx);

        // The exact output format is defined by PrimitiveUtf8StringWriter;
        // we assert that something was written and it contains the zone id.
        String output = out.toString();
        assertThat(output, not(isEmptyOrNullString()));
        assertThat(output, containsString(zone.getId()));
    }
}
