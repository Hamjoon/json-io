package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class ZoneIdWriterTest {

    private final ZoneIdWriter writer = new ZoneIdWriter();

    /** 
     * Verify that {@code extractString} returns the correct ZoneId ID for a variety of
     * standard and custom ZoneId instances.
     */
    @Test
    public void testExtractStringVariousZoneIds() {
        // UTC
        ZoneId utc = ZoneId.of("UTC");
        assertEquals("UTC", writer.extractString(utc));

        // A region based ZoneId
        ZoneId newYork = ZoneId.of("America/New_York");
        assertEquals("America/New_York", writer.extractString(newYork));

        // A fixed offset ZoneId (e.g., GMT+02:00)
        ZoneId offset = ZoneId.ofOffset("GMT", ZoneOffset.ofHours(2));
        assertEquals("GMT+02:00", writer.extractString(offset));

        // System default (may vary per environment, but we can still assert non‑null)
        ZoneId systemDefault = ZoneId.systemDefault();
        assertNotNull(writer.extractString(systemDefault));
        assertEquals(systemDefault.getId(), writer.extractString(systemDefault));
    }

    /**
     * Passing {@code null} to {@code extractString} should result in a {@link NullPointerException}
     * because the method attempts to dereference the casted object.
     */
    @Test(expected = NullPointerException.class)
    public void testExtractStringNullThrowsNPE() {
        writer.extractString(null);
    }

    /**
     * Passing an object that is not a {@link ZoneId} should cause a {@link ClassCastException}
     * due to the explicit cast in the implementation.
     */
    @Test(expected = ClassCastException.class)
    public void testExtractStringInvalidObjectThrowsClassCastException() {
        writer.extractString("not-a-zone-id");
    }

    /**
     * Verify that {@code writePrimitiveForm} writes the exact string returned by {@code extractString}
     * to the supplied {@link Writer}.  The contract of {@code PrimitiveUtf8StringWriter} (the superclass)
     * is to write the raw UTF‑8 string without additional quoting.
     */
    @Test
    public void testWritePrimitiveFormWritesCorrectString() throws IOException {
        ZoneId zone = ZoneId.of("Europe/Paris");
        String expected = writer.extractString(zone);

        StringWriter sw = new StringWriter();
        WriterContext mockContext = null; // WriterContext is not used by the current implementation

        // The method under test
        writer.writePrimitiveForm(zone, sw, mockContext);

        String actual = sw.toString();
        assertEquals("The writer should output exactly the ZoneId ID", expected, actual);
    }

    /**
     * Ensure that {@code writePrimitiveForm} propagates {@link IOException} from the underlying
     * {@link Writer}.  We use a {@link java.io.Writer} that deliberately throws an exception.
     */
    @Test(expected = IOException.class)
    public void testWritePrimitiveFormPropagatesIOException() throws IOException {
        ZoneId zone = ZoneId.of("Asia/Tokyo");

        Writer failingWriter = new Writer() {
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

        writer.writePrimitiveForm(zone, failingWriter, null);
    }
}
