package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.time.Duration;

import static org.junit.Assert.*;

public class DurationWriterTest {

    /**
     * Helper method to create a JsonWriter that can be used as a WriterContext.
     */
    private WriterContext createWriterContext() {
        // JsonWriter implements WriterContext and can be instantiated with a dummy OutputStream.
        OutputStream dummy = new OutputStream() {
            @Override public void write(int b) throws IOException { /* discard */ }
        };
        return new JsonWriter(dummy);
    }

    @Test
    public void testWritePrimitiveForm_WritesCorrectJsonString_ForPositiveDuration() throws IOException {
        Duration duration = Duration.ofHours(5)
                                   .plusMinutes(30)
                                   .plusSeconds(15)
                                   .plusNanos(123_456_789);
        String expected = "\"PT5H30M15.123456789S\"";

        DurationWriter writer = new DurationWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = createWriterContext();

        writer.writePrimitiveForm(duration, out, ctx);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testWritePrimitiveForm_WritesCorrectJsonString_ForZeroDuration() throws IOException {
        Duration zero = Duration.ZERO;
        String expected = "\"PT0S\"";

        DurationWriter writer = new DurationWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = createWriterContext();

        writer.writePrimitiveForm(zero, out, ctx);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testWritePrimitiveForm_WritesCorrectJsonString_ForNegativeDuration() throws IOException {
        Duration negative = Duration.ofSeconds(-42);
        String expected = "\"PT-42S\"";

        DurationWriter writer = new DurationWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = createWriterContext();

        writer.writePrimitiveForm(negative, out, ctx);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testExtractString_ReturnsDurationToString() {
        Duration duration = Duration.ofMinutes(123);
        DurationWriter writer = new DurationWriter();

        // PrimitiveUtf8StringWriter provides extractString – it should delegate to toString()
        String extracted = writer.extractString(duration);
        assertEquals(duration.toString(), extracted);
    }

    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullDuration_ThrowsNullPointerException() throws IOException {
        DurationWriter writer = new DurationWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = createWriterContext();

        // Passing null should cause a NullPointerException when casting to Duration
        writer.writePrimitiveForm(null, out, ctx);
    }

    @Test
    public void testWritePrimitiveForm_IOExceptionPropagates() {
        Duration duration = Duration.ofSeconds(10);
        DurationWriter writer = new DurationWriter();
        Writer faultyWriter = new Writer() {
            @Override public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }
            @Override public void flush() throws IOException { /* no-op */ }
            @Override public void close() throws IOException { /* no-op */ }
        };
        WriterContext ctx = createWriterContext();

        try {
            writer.writePrimitiveForm(duration, faultyWriter, ctx);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }
}
