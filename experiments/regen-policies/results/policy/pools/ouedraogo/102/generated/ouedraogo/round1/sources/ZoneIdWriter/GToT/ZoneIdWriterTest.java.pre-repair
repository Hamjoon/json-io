package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class ZoneIdWriterTest {

    /** The class under test – a concrete implementation of PrimitiveUtf8StringWriter. */
    private final ZoneIdWriter writer = new ZoneIdWriter();

    /* -------------------------------------------------
     *  Public methods of ZoneIdWriter (including inherited)
     *  -------------------------------------------------
     *  1. String extractString(Object o)               – overridden
     *  2. void writePrimitiveForm(Object o,
     *                              Writer output,
     *                              WriterContext writerContext) throws IOException
     *     – inherited from Writers.PrimitiveUtf8StringWriter
     * ------------------------------------------------- */

    // -----------------------------------------------------------------------
    // Basic (typical) usage tests
    // -----------------------------------------------------------------------

    /** Typical case – a valid ZoneId should return its identifier string. */
    @Test
    public void testExtractString_Typical() {
        ZoneId zone = ZoneId.of("America/New_York");
        String result = writer.extractString(zone);
        assertEquals("America/New_York", result);
    }

    /** writePrimitiveForm should write the ZoneId identifier to the supplied Writer. */
    @Test
    public void testWritePrimitiveForm_Typical() throws IOException {
        ZoneId zone = ZoneId.of("UTC");
        StringWriter out = new StringWriter();
        WriterContext ctx = Mockito.mock(WriterContext.class);

        writer.writePrimitiveForm(zone, out, ctx);

        assertEquals("UTC", out.toString());
    }

    // -----------------------------------------------------------------------
    // Edge‑case and exception tests for extractString
    // -----------------------------------------------------------------------

    /** Passing a non‑ZoneId object must result in a ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testExtractString_WrongType() {
        writer.extractString("not a ZoneId");
    }

    /** Passing null must result in a NullPointerException (the cast fails). */
    @Test(expected = NullPointerException.class)
    public void testExtractString_Null() {
        writer.extractString(null);
    }

    // -----------------------------------------------------------------------
    // Edge‑case and exception tests for writePrimitiveForm
    // -----------------------------------------------------------------------

    /** writePrimitiveForm with a non‑ZoneId argument should propagate the ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_WrongType() throws IOException {
        StringWriter out = new StringWriter();
        WriterContext ctx = Mockito.mock(WriterContext.class);
        writer.writePrimitiveForm("invalid", out, ctx);
    }

    /** writePrimitiveForm with a null object must throw NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullObject() throws IOException {
        StringWriter out = new StringWriter();
        WriterContext ctx = Mockito.mock(WriterContext.class);
        writer.writePrimitiveForm(null, out, ctx);
    }

    /** writePrimitiveForm with a null Writer must throw NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullWriter() throws IOException {
        ZoneId zone = ZoneId.of("Europe/Paris");
        WriterContext ctx = Mockito.mock(WriterContext.class);
        writer.writePrimitiveForm(zone, null, ctx);
    }

    /** writePrimitiveForm with a null WriterContext must throw NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullContext() throws IOException {
        ZoneId zone = ZoneId.of("Europe/Paris");
        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(zone, out, null);
    }
}
