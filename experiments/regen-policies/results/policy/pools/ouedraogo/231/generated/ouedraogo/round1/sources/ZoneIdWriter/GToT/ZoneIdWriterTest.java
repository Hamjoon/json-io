package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class ZoneIdWriterTest {

    /**
     * Helper to create a fresh ZoneIdWriter instance.
     */
    private ZoneIdWriter newWriter() {
        return new ZoneIdWriter();
    }

    /* -------------------------------------------------------
     *  Tests for extractString(Object)
     * ------------------------------------------------------- */

    @Test
    public void testExtractString_WithValidZoneId_ReturnsId() {
        ZoneIdWriter writer = newWriter();
        ZoneId zone = ZoneId.of("America/New_York");
        String result = writer.extractString(zone);
        assertEquals("America/New_York", result);
    }

    @Test
    public void testExtractString_WithNull_ThrowsNullPointerException() {
        ZoneIdWriter writer = newWriter();
        try {
            writer.extractString(null);
            fail("Expected NullPointerException when passing null to extractString");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testExtractString_WithNonZoneIdObject_ThrowsClassCastException() {
        ZoneIdWriter writer = newWriter();
        Object notAZone = "I am not a ZoneId";
        try {
            writer.extractString(notAZone);
            fail("Expected ClassCastException when passing non‑ZoneId object to extractString");
        } catch (ClassCastException e) {
            // expected
        }
    }

    /* -------------------------------------------------------
     *  Tests for writePrimitiveForm(Object, Writer, WriterContext)
     * ------------------------------------------------------- */

    @Test
    public void testWritePrimitiveForm_WithValidZoneId_WritesId() throws IOException {
        ZoneIdWriter writer = newWriter();
        ZoneId zone = ZoneId.of("UTC");
        Writer output = new StringWriter();
        WriterContext ctx = new WriterContext(); // assume default ctor is available

        writer.writePrimitiveForm(zone, output, ctx);
        assertEquals("UTC", output.toString());
    }

    @Test
    public void testWritePrimitiveForm_WithNullObject_ThrowsNullPointerException() throws IOException {
        ZoneIdWriter writer = newWriter();
        Writer output = new StringWriter();
        WriterContext ctx = new WriterContext();

        try {
            writer.writePrimitiveForm(null, output, ctx);
            fail("Expected NullPointerException when passing null object to writePrimitiveForm");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testWritePrimitiveForm_WithNullWriter_ThrowsNullPointerException() throws IOException {
        ZoneIdWriter writer = newWriter();
        ZoneId zone = ZoneId.of("Europe/Paris");
        WriterContext ctx = new WriterContext();

        try {
            writer.writePrimitiveForm(zone, null, ctx);
            fail("Expected NullPointerException when passing null Writer to writePrimitiveForm");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testWritePrimitiveForm_WithNonZoneIdObject_ThrowsClassCastException() throws IOException {
        ZoneIdWriter writer = newWriter();
        Object notAZone = Integer.valueOf(42);
        Writer output = new StringWriter();
        WriterContext ctx = new WriterContext();

        try {
            writer.writePrimitiveForm(notAZone, output, ctx);
            fail("Expected ClassCastException when passing non‑ZoneId object to writePrimitiveForm");
        } catch (ClassCastException e) {
            // expected
        }
    }

    @Test
    public void testWritePrimitiveForm_WithNullWriterContext_AllowsNullContext() throws IOException {
        // Some implementations may tolerate a null WriterContext; this test ensures
        // that no NPE is thrown if the library permits it.
        ZoneIdWriter writer = newWriter();
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        Writer output = new StringWriter();

        // If a NullPointerException is thrown, the test will fail, which is
        // acceptable because the contract of PrimitiveUtf8StringWriter does not
        // explicitly forbid a null context.
        writer.writePrimitiveForm(zone, output, null);
        assertEquals("Asia/Tokyo", output.toString());
    }
}
