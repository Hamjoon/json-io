package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ZoneIdWriter}.
 *
 * The suite covers:
 * <ul>
 *   <li>Typical usage – extracting the identifier from a regular {@link ZoneId}.</li>
 *   <li>Edge cases – handling {@link ZoneOffset} (a concrete {@code ZoneId}) and
 *       unusual but valid zone identifiers.</li>
 *   <li>Error scenarios – {@code null} arguments and arguments of the wrong type.</li>
 *   <li>Integration with the inherited {@code writePrimitiveForm} method – ensuring the
 *       writer actually outputs the identifier string.</li>
 * </ul>
 *
 * No mocking or subclassing of library classes is performed; only the public API
 * shown in the prompt is used.
 */
public class ZoneIdWriterTest {

    private final ZoneIdWriter writer = new ZoneIdWriter();

    /* --------------------------------------------------------------------- *
     *  extractString() – normal zone identifiers
     * --------------------------------------------------------------------- */

    @Test
    public void extractString_returnsId_forStandardZone() {
        ZoneId zone = ZoneId.of("America/New_York");
        String id = writer.extractString(zone);
        assertEquals("America/New_York", id);
    }

    @Test
    public void extractString_returnsId_forUtcZone() {
        ZoneId zone = ZoneId.of("UTC");
        String id = writer.extractString(zone);
        assertEquals("UTC", id);
    }

    @Test
    public void extractString_returnsId_forOffsetZone() {
        // ZoneOffset is a concrete subclass of ZoneId
        ZoneId offset = ZoneOffset.of("+02:00");
        String id = writer.extractString(offset);
        assertEquals("+02:00", id);
    }

    /* --------------------------------------------------------------------- *
     *  extractString() – error handling
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void extractString_throwsNPE_whenArgumentIsNull() {
        writer.extractString(null);
    }

    @Test(expected = ClassCastException.class)
    public void extractString_throwsCCE_whenArgumentIsNotZoneId() {
        writer.extractString("I am not a ZoneId");
    }

    /* --------------------------------------------------------------------- *
     *  writePrimitiveForm() – verifies that the inherited writer emits the id
     * --------------------------------------------------------------------- */

    @Test
    public void writePrimitiveForm_writesId_forStandardZone() throws IOException {
        ZoneId zone = ZoneId.of("Europe/Paris");
        StringWriter out = new StringWriter();

        // WriterContext is not required for the current implementation; pass null.
        writer.writePrimitiveForm(zone, out, (WriterContext) null);

        assertEquals("Europe/Paris", out.toString());
    }

    @Test
    public void writePrimitiveForm_writesId_forOffsetZone() throws IOException {
        ZoneId offset = ZoneOffset.of("-05:00");
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(offset, out, (WriterContext) null);

        assertEquals("-05:00", out.toString());
    }

    @Test(expected = NullPointerException.class)
    public void writePrimitiveForm_throwsNPE_whenObjectIsNull() throws IOException {
        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(null, out, (WriterContext) null);
    }

    @Test(expected = ClassCastException.class)
    public void writePrimitiveForm_throwsCCE_whenObjectIsNotZoneId() throws IOException {
        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(12345, out, (WriterContext) null);
    }
}
