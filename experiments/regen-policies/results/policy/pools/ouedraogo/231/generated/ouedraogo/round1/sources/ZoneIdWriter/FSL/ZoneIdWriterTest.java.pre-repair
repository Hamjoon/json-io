package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.time.ZoneId;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ZoneIdWriterTest {

    private final ZoneIdWriter writer = new ZoneIdWriter();

    /**
     * Verify that {@link ZoneIdWriter#extractString(Object)} returns the exact zone identifier
     * for a variety of {@link ZoneId} instances.
     */
    @Test
    public void testExtractStringReturnsExactId() {
        ZoneId utc = ZoneId.of("UTC");
        ZoneId ny = ZoneId.of("America/New_York");
        ZoneId fixed = ZoneId.of("GMT+02:00");
        ZoneId offset = ZoneId.of("+05:30");

        assertEquals("UTC", writer.extractString(utc));
        assertEquals("America/New_York", writer.extractString(ny));
        assertEquals("GMT+02:00", writer.extractString(fixed));
        assertEquals("+05:30", writer.extractString(offset));
    }

    /**
     * The implementation casts the argument to {@link ZoneId} without a null‑check.
     * Supplying {@code null} must therefore result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testExtractStringWithNullThrowsNPE() {
        writer.extractString(null);
    }

    /**
     * The inherited {@code writePrimitiveForm} method should write a representation of the
     * {@link ZoneId} to the supplied {@link java.io.Writer}.  The exact format (quoted or not)
     * is an implementation detail of the superclass, but the zone identifier must appear
     * somewhere in the output.  This test asserts that the output contains the identifier.
     */
    @Test
    public void testWritePrimitiveFormWritesZoneId() throws IOException {
        ZoneId zone = ZoneId.of("Europe/Paris");
        StringWriter out = new StringWriter();

        // WriterContext is not required for the current implementation; passing null is acceptable.
        writer.writePrimitiveForm(zone, out, null);

        String result = out.toString();
        // The result must contain the zone id, regardless of surrounding quotes or escaping.
        assertThat(result, containsString("Europe/Paris"));
    }

    /**
     * Passing a {@code null} object to {@code writePrimitiveForm} should result in a
     * {@link NullPointerException} because the superclass implementation eventually calls
     * {@code extractString}, which casts the argument to {@link ZoneId}.
     */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveFormWithNullObjectThrowsNPE() throws IOException {
        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(null, out, null);
    }

    /**
     * Verify that {@code writePrimitiveForm} does not depend on a non‑null {@link WriterContext}.
     * Supplying a dummy (non‑null) context should behave identically to supplying {@code null}.
     */
    @Test
    public void testWritePrimitiveFormWithNonNullWriterContext() throws IOException {
        // Create a minimal stub for WriterContext – we only need an instance, no behaviour.
        WriterContext dummyContext = new WriterContext() {
            // No methods to implement; this anonymous class merely satisfies the type system.
        };

        ZoneId zone = ZoneId.of("Asia/Tokyo");
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(zone, out, dummyContext);

        String result = out.toString();
        assertThat(result, containsString("Asia/Tokyo"));
    }
}
