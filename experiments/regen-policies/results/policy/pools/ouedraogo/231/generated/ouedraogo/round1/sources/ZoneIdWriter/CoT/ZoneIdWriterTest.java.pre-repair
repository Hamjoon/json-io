package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class ZoneIdWriterTest {

    /**
     * Basic functionality test – verifies that extractString returns the exact
     * identifier of a regular ZoneId instance.
     */
    @Test
    public void testExtractStringBasic() {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId zone = ZoneId.of("America/New_York");
        String id = writer.extractString(zone);
        assertEquals("America/New_York", id);
    }

    /**
     * Test with a well‑known UTC ZoneId.
     */
    @Test
    public void testExtractStringUtc() {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId utc = ZoneId.of("UTC");
        assertEquals("UTC", writer.extractString(utc));
    }

    /**
     * Test with a fixed‑offset ZoneId (e.g., +02:00).
     */
    @Test
    public void testExtractStringFixedOffset() {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId offset = ZoneId.of("+02:00");
        assertEquals("+02:00", writer.extractString(offset));
    }

    /**
     * Edge case – passing {@code null} should result in a {@link NullPointerException}
     * because the method casts the argument to {@link ZoneId} and then dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testExtractStringNull() {
        ZoneIdWriter writer = new ZoneIdWriter();
        writer.extractString(null);
    }

    /**
     * Edge case – passing an object that is not a {@link ZoneId} should cause a
     * {@link ClassCastException}. The method does an unchecked cast.
     */
    @Test(expected = ClassCastException.class)
    public void testExtractStringWrongType() {
        ZoneIdWriter writer = new ZoneIdWriter();
        Object notAZoneId = "I am not a ZoneId";
        writer.extractString(notAZoneId);
    }

    /**
     * Verify that the inherited {@code writePrimitiveForm} method (provided by
     * {@code Writers.PrimitiveUtf8StringWriter}) writes the correct UTF‑8 string
     * representation when supplied with a valid {@link ZoneId}.  The concrete
     * implementation of {@code writePrimitiveForm} writes the string returned
     * by {@code extractString} to the supplied {@link java.io.Writer}.
     *
     * This test does not depend on the internal details of the superclass – it
     * simply ensures that no exception is thrown and that the output matches the
     * expected identifier.
     */
    @Test
    public void testWritePrimitiveFormWritesCorrectString() throws IOException {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId zone = ZoneId.of("Europe/Paris");
        StringWriter out = new StringWriter();
        WriterContext ctx = null; // WriterContext is not used by the current implementation; null is acceptable.

        // The method may throw IOException; let the test fail if it does.
        writer.writePrimitiveForm(zone, out, ctx);

        // The PrimitiveUtf8StringWriter implementation writes the raw identifier,
        // not JSON‑quoted, so we expect exactly "Europe/Paris".
        assertEquals("Europe/Paris", out.toString());
    }
}
