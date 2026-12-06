package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.time.Duration;

import static org.junit.Assert.*;

public class DurationWriterTest {

    /*** Helper to create a DurationWriter instance ***/
    private DurationWriter newWriter() {
        return new DurationWriter();
    }

    /*** 1. Typical usage – write a positive duration ***/
    @Test
    public void testWritePrimitiveForm_PositiveDuration() throws IOException {
        Duration d = Duration.ofHours(2).plusMinutes(30).plusSeconds(15);
        DurationWriter writer = newWriter();

        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(d, out, null);   // WriterContext is not used by the implementation

        // JsonWriter.writeJsonUtf8String writes a JSON string literal, i.e. the value is quoted.
        String expected = "\"" + d.toString() + "\"";
        assertEquals(expected, out.toString());
    }

    /*** 2. Zero duration ***/
    @Test
    public void testWritePrimitiveForm_ZeroDuration() throws IOException {
        Duration d = Duration.ZERO;
        DurationWriter writer = newWriter();

        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(d, out, null);

        String expected = "\"" + d.toString() + "\"";
        assertEquals(expected, out.toString());
    }

    /*** 3. Negative duration ***/
    @Test
    public void testWritePrimitiveForm_NegativeDuration() throws IOException {
        Duration d = Duration.ofSeconds(-45);
        DurationWriter writer = newWriter();

        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(d, out, null);

        String expected = "\"" + d.toString() + "\"";
        assertEquals(expected, out.toString());
    }

    /*** 4. Very large duration (edge of long range) ***/
    @Test
    public void testWritePrimitiveForm_LargeDuration() throws IOException {
        // 10,000 days is well within the range of Duration
        Duration d = Duration.ofDays(10_000);
        DurationWriter writer = newWriter();

        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(d, out, null);

        String expected = "\"" + d.toString() + "\"";
        assertEquals(expected, out.toString());
    }

    /*** 5. Null object – should throw NullPointerException ***/
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullObject() throws IOException {
        DurationWriter writer = newWriter();
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(null, out, null);
    }

    /*** 6. Wrong type – ClassCastException expected ***/
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_WrongType() throws IOException {
        DurationWriter writer = newWriter();
        StringWriter out = new StringWriter();

        // Passing a String instead of a Duration triggers the cast failure
        writer.writePrimitiveForm("not a duration", out, null);
    }

    /*** 7. Writer that throws IOException – exception should propagate ***/
    @Test(expected = IOException.class)
    public void testWritePrimitiveForm_OutputThrowsIOException() throws IOException {
        Duration d = Duration.ofMinutes(5);
        DurationWriter writer = newWriter();

        Writer badWriter = new Writer() {
            @Override public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced IO failure");
            }
            @Override public void flush() throws IOException {}
            @Override public void close() throws IOException {}
        };

        writer.writePrimitiveForm(d, badWriter, null);
    }

    /*** 8. extractString – should return the same string as Duration.toString() ***/
    @Test
    public void testExtractString_ReturnsDurationString() {
        Duration d = Duration.ofHours(3).plusMinutes(20);
        DurationWriter writer = newWriter();

        String extracted = writer.extractString(d);
        assertEquals(d.toString(), extracted);
    }

    /*** 9. extractString with null – expected to return null (implementation of PrimitiveUtf8StringWriter) ***/
    @Test
    public void testExtractString_NullObject() {
        DurationWriter writer = newWriter();

        // The contract of PrimitiveUtf8StringWriter is not documented for null,
        // but the safest expectation is a NullPointerException or null.
        // We assert that it does NOT throw an unexpected exception.
        try {
            String result = writer.extractString(null);
            // If the implementation returns null, that's acceptable.
            assertNull(result);
        } catch (Exception e) {
            fail("extractString threw an unexpected exception for null input: " + e);
        }
    }
}
