package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.time.Duration;

import static org.junit.Assert.*;

public class DurationWriterTest {

    /**
     * Helper Writer that always throws an IOException when any write is attempted.
     */
    private static class ThrowingWriter extends Writer {
        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced IOException");
        }

        @Override
        public void flush() throws IOException {
            // no‑op
        }

        @Override
        public void close() throws IOException {
            // no‑op
        }
    }

    @Test
    public void testWritePrimitiveFormTypical() throws IOException {
        Duration duration = Duration.ofSeconds(123);
        DurationWriter writer = new DurationWriter();

        StringWriter out = new StringWriter();
        // JsonWriter implements WriterContext, we can use a simple instance.
        WriterContext ctx = new JsonWriter(new OutputStream() {
            @Override public void write(int b) { /* discard */ }
        });

        writer.writePrimitiveForm(duration, out, ctx);
        // JsonWriter.writeJsonUtf8String surrounds the string with double quotes.
        assertEquals("\"PT123S\"", out.toString());
    }

    @Test
    public void testWritePrimitiveFormZero() throws IOException {
        Duration duration = Duration.ZERO;
        DurationWriter writer = new DurationWriter();

        StringWriter out = new StringWriter();
        WriterContext ctx = new JsonWriter(new OutputStream() {
            @Override public void write(int b) { /* discard */ }
        });

        writer.writePrimitiveForm(duration, out, ctx);
        assertEquals("\"PT0S\"", out.toString());
    }

    @Test
    public void testWritePrimitiveFormNegative() throws IOException {
        Duration duration = Duration.ofSeconds(-5);
        DurationWriter writer = new DurationWriter();

        StringWriter out = new StringWriter();
        WriterContext ctx = new JsonWriter(new OutputStream() {
            @Override public void write(int b) { /* discard */ }
        });

        writer.writePrimitiveForm(duration, out, ctx);
        assertEquals("\"PT-5S\"", out.toString());
    }

    @Test
    public void testWritePrimitiveFormNullThrows() {
        DurationWriter writer = new DurationWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = new JsonWriter(new OutputStream() {
            @Override public void write(int b) { /* discard */ }
        });

        try {
            writer.writePrimitiveForm(null, out, ctx);
            fail("Expected NullPointerException when passing null Duration");
        } catch (NullPointerException e) {
            // expected
        } catch (IOException e) {
            fail("Did not expect IOException, got: " + e);
        }
    }

    @Test
    public void testWritePrimitiveFormWriterIOException() {
        Duration duration = Duration.ofSeconds(10);
        DurationWriter writer = new DurationWriter();

        Writer throwingWriter = new ThrowingWriter();
        WriterContext ctx = new JsonWriter(new OutputStream() {
            @Override public void write(int b) { /* discard */ }
        });

        try {
            writer.writePrimitiveForm(duration, throwingWriter, ctx);
            fail("Expected IOException from the underlying Writer");
        } catch (IOException e) {
            assertEquals("forced IOException", e.getMessage());
        }
    }

    @Test
    public void testExtractString() {
        Duration duration = Duration.ofMinutes(2).plusSeconds(30);
        DurationWriter writer = new DurationWriter();

        // PrimitiveUtf8StringWriter defines extractString(Object)
        String extracted = writer.extractString(duration);
        assertEquals(duration.toString(), extracted);
    }
}
