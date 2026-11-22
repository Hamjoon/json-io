package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.Writers;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class DurationWriterTest {

    /** 
     * Public methods of {@link DurationWriter}
     * -------------------------------------------------
     * 1. void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException
     * 2. String extractString(Object o)                // inherited from Writers.PrimitiveUtf8StringWriter
     */

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testWritePrimitiveFormWritesJsonString() throws IOException {
        Duration d = Duration.ofSeconds(123, 456_000_000); // PT123.456S
        StringWriter sw = new StringWriter();
        DurationWriter writer = new DurationWriter();

        writer.writePrimitiveForm(d, sw, null);

        String expected = "\"PT123.456S\"";   // JsonWriter.writeJsonUtf8String adds surrounding quotes
        assertEquals(expected, sw.toString());
    }

    @Test
    public void testWritePrimitiveFormWithZeroDuration() throws IOException {
        Duration d = Duration.ZERO; // PT0S
        StringWriter sw = new StringWriter();
        new DurationWriter().writePrimitiveForm(d, sw, null);
        assertEquals("\"PT0S\"", sw.toString());
    }

    @Test
    public void testWritePrimitiveFormWithNegativeDuration() throws IOException {
        Duration d = Duration.ofSeconds(-5); // PT-5S
        StringWriter sw = new StringWriter();
        new DurationWriter().writePrimitiveForm(d, sw, null);
        assertEquals("\"PT-5S\"", sw.toString());
    }

    // -----------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveFormNullObjectThrowsNPE() throws IOException {
        StringWriter sw = new StringWriter();
        new DurationWriter().writePrimitiveForm(null, sw, null);
    }

    @Test
    public void testWritePrimitiveFormPropagatesIOException() {
        Duration d = Duration.ofSeconds(1);
        Writer failingWriter = new Writer() {
            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }
            @Override public void flush() throws IOException {}
            @Override public void close() throws IOException {}
        };
        DurationWriter writer = new DurationWriter();
        try {
            writer.writePrimitiveForm(d, failingWriter, null);
            fail("Expected IOException to be thrown");
        } catch (IOException ex) {
            assertEquals("forced failure", ex.getMessage());
        }
    }

    // -----------------------------------------------------------------
    // Tests for the inherited extractString method
    // -----------------------------------------------------------------

    @Test
    public void testExtractStringReturnsDurationToString() {
        Duration d = Duration.ofMinutes(2).plusSeconds(30); // PT2M30S
        DurationWriter writer = new DurationWriter();
        String extracted = writer.extractString(d);
        assertEquals(d.toString(), extracted);
    }

    @Test
    public void testExtractStringWithNonDurationObject() {
        Integer value = 42;
        DurationWriter writer = new DurationWriter();
        String extracted = writer.extractString(value);
        assertEquals(value.toString(), extracted);
    }
}
