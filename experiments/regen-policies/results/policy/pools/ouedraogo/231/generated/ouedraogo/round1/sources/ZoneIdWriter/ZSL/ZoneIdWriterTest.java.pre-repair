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

    /**
     * Helper that creates a fresh ZoneIdWriter instance.
     */
    private ZoneIdWriter newWriter() {
        return new ZoneIdWriter();
    }

    @Test
    public void testExtractString_WithStandardUtc() {
        ZoneId utc = ZoneId.of("UTC");
        ZoneIdWriter writer = newWriter();

        String result = writer.extractString(utc);
        assertEquals("UTC", result);
    }

    @Test
    public void testExtractString_WithRegionId() {
        ZoneId newYork = ZoneId.of("America/New_York");
        ZoneIdWriter writer = newWriter();

        String result = writer.extractString(newYork);
        assertEquals("America/New_York", result);
    }

    @Test
    public void testExtractString_WithOffsetId() {
        ZoneId offset = ZoneId.of("GMT+02:00");
        ZoneIdWriter writer = newWriter();

        String result = writer.extractString(offset);
        assertEquals("GMT+02:00", result);
    }

    @Test(expected = NullPointerException.class)
    public void testExtractString_NullArgument() {
        ZoneIdWriter writer = newWriter();
        // This should throw NPE because the method casts null to ZoneId and then dereferences it.
        writer.extractString(null);
    }

    @Test
    public void testExtractString_WithInvalidObject() {
        ZoneIdWriter writer = newWriter();
        Object notAZoneId = "I am not a ZoneId";

        try {
            writer.extractString(notAZoneId);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException e) {
            // expected exception
            assertTrue(e.getMessage().contains("java.time.ZoneId"));
        }
    }

    /**
     * Verifies that the inherited {@code writePrimitiveForm} method writes exactly the string
     * returned by {@code extractString}. The implementation of {@code PrimitiveUtf8StringWriter}
     * writes the raw UTF‑8 string to the supplied {@link java.io.Writer}.
     */
    @Test
    public void testWritePrimitiveForm_WritesCorrectString() throws IOException {
        ZoneId zone = ZoneId.of("Europe/Paris");
        ZoneIdWriter writer = newWriter();

        StringWriter out = new StringWriter();
        // WriterContext is part of the library; we do not need any specific behaviour for this test,
        // so we provide a mock instance.
        WriterContext mockContext = Mockito.mock(WriterContext.class);

        writer.writePrimitiveForm(zone, out, mockContext);
        out.flush();

        // The writer should have written exactly the zone id string.
        assertEquals("Europe/Paris", out.toString());
    }

    /**
     * Ensures that {@code writePrimitiveForm} propagates IOExceptions from the underlying writer.
     */
    @Test
    public void testWritePrimitiveForm_PropagatesIOException() throws IOException {
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        ZoneIdWriter writer = newWriter();

        // A Writer that always throws IOException on write().
        java.io.Writer failingWriter = new java.io.Writer() {
            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public void flush() throws IOException {
                // no‑op
            }

            @Override
            public void close() throws IOException {
                // no‑op
            }
        };

        WriterContext mockContext = Mockito.mock(WriterContext.class);

        try {
            writer.writePrimitiveForm(zone, failingWriter, mockContext);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }
}
