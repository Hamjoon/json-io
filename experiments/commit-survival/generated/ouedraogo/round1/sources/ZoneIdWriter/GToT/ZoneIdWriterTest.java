package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ZoneIdWriterTest {

    // -----------------------------------------------------------------
    // Public methods of ZoneIdWriter (including inherited ones)
    // -----------------------------------------------------------------
    // 1. String extractString(Object o)               – overrides PrimitiveUtf8StringWriter
    // 2. void writePrimitiveForm(Object o,
    //                              Writer output,
    //                              WriterContext writerContext) throws IOException
    //    – inherited from Writers.PrimitiveUtf8StringWriter
    // -----------------------------------------------------------------

    private final ZoneIdWriter writer = new ZoneIdWriter();

    // -------------------------------------------------------------
    // Basic functionality tests for extractString(Object)
    // -------------------------------------------------------------
    @Test
    public void testExtractString_ReturnsZoneIdId() {
        ZoneId utc = ZoneId.of("UTC");
        String result = writer.extractString(utc);
        assertEquals("UTC", result);
    }

    // -------------------------------------------------------------
    // Edge‑case / exception tests for extractString(Object)
    // -------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testExtractString_NullArgument_ThrowsNPE() {
        writer.extractString(null);
    }

    @Test(expected = ClassCastException.class)
    public void testExtractString_WrongType_ThrowsClassCastException() {
        writer.extractString("not a ZoneId");
    }

    // -------------------------------------------------------------
    // Basic functionality tests for writePrimitiveForm(...)
    // -------------------------------------------------------------
    @Test
    public void testWritePrimitiveForm_WritesCorrectId() throws IOException {
        ZoneId zone = ZoneId.of("America/New_York");
        StringWriter out = new StringWriter();
        WriterContext mockContext = Mockito.mock(WriterContext.class);

        writer.writePrimitiveForm(zone, out, mockContext);

        String written = out.toString();
        // PrimitiveUtf8StringWriter writes the extracted string; we verify the id is present.
        assertThat(written, containsString("America/New_York"));
    }

    // -------------------------------------------------------------
    // Edge‑case / exception tests for writePrimitiveForm(...)
    // -------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullObject_ThrowsNPE() throws IOException {
        StringWriter out = new StringWriter();
        WriterContext mockContext = Mockito.mock(WriterContext.class);
        writer.writePrimitiveForm(null, out, mockContext);
    }

    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_WrongType_ThrowsClassCastException() throws IOException {
        StringWriter out = new StringWriter();
        WriterContext mockContext = Mockito.mock(WriterContext.class);
        writer.writePrimitiveForm("not a ZoneId", out, mockContext);
    }

    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullWriter_ThrowsNPE() throws IOException {
        ZoneId zone = ZoneId.of("UTC");
        WriterContext mockContext = Mockito.mock(WriterContext.class);
        writer.writePrimitiveForm(zone, null, mockContext);
    }

    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullWriterContext_ThrowsNPE() throws IOException {
        ZoneId zone = ZoneId.of("UTC");
        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(zone, out, null);
    }
}
