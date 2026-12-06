package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import java.time.ZoneId;
import java.io.StringWriter;
import java.io.IOException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ZoneIdWriter}.
 *
 * The class under test only overrides {@code extractString(Object)} from
 * {@link Writers.PrimitiveUtf8StringWriter}.  The test suite therefore focuses on
 * verifying that this method behaves correctly for a variety of inputs and
 * that the class conforms to the expected inheritance hierarchy.
 *
 * The tests are written using JUnit 4 and avoid any external mocking frameworks
 * as required by the task description.
 */
public class ZoneIdWriterTest {

    /** The instance under test. */
    private final ZoneIdWriter writer = new ZoneIdWriter();

    /* ----------------------------------------------------------------------
     * extractString(Object) – positive test cases
     * ---------------------------------------------------------------------- */

    @Test
    public void extractString_ReturnsId_ForStandardZone() {
        ZoneId zone = ZoneId.of("America/New_York");
        String result = writer.extractString(zone);
        assertThat(result, is("America/New_York"));
    }

    @Test
    public void extractString_ReturnsId_ForUtcZone() {
        ZoneId utc = ZoneId.of("UTC");
        String result = writer.extractString(utc);
        assertThat(result, is("UTC"));
    }

    @Test
    public void extractString_ReturnsId_ForFixedOffsetZone() {
        ZoneId offset = ZoneId.of("UTC+02:00");
        String result = writer.extractString(offset);
        assertThat(result, is("UTC+02:00"));
    }

    /* ----------------------------------------------------------------------
     * extractString(Object) – negative test cases
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void extractString_ThrowsNPE_WhenArgumentIsNull() {
        writer.extractString(null);
    }

    @Test
    public void extractString_ThrowsClassCastException_WhenArgumentIsNotZoneId() {
        Object notAZone = "I am not a ZoneId";
        try {
            writer.extractString(notAZone);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException e) {
            // Expected path – verify message contains the offending class name
            assertThat(e.getMessage(), containsString("java.lang.String"));
        }
    }

    /* ----------------------------------------------------------------------
     * Inheritance & type‑safety checks
     * ---------------------------------------------------------------------- */

    @Test
    public void writer_IsInstanceOf_PrimitiveUtf8StringWriter() {
        assertTrue(writer instanceof Writers.PrimitiveUtf8StringWriter);
    }

    @Test
    public void writer_IsInstanceOf_PrimitiveTypeWriter() {
        // PrimitiveUtf8StringWriter extends PrimitiveTypeWriter, so the writer must also be an instance of that class.
        assertTrue(writer instanceof com.cedarsoftware.io.Writers.PrimitiveTypeWriter);
    }

    /* ----------------------------------------------------------------------
     * Integration‑like test for the inherited writePrimitiveForm method
     * ---------------------------------------------------------------------- */
    @Test
    public void writePrimitiveForm_WritesCorrectString_ToWriter() throws IOException {
        // The concrete implementation of writePrimitiveForm is defined in the superclass.
        // We exercise it with a real Writer to ensure no unexpected exceptions are thrown
        // and that the output contains the expected ZoneId string.
        ZoneId zone = ZoneId.of("Europe/Paris");
        StringWriter out = new StringWriter();

        // WriterContext is part of the library; we do not need a real instance for this simple test.
        // Passing null is acceptable as the default implementation does not dereference it.
        writer.writePrimitiveForm(zone, out, null);

        String written = out.toString();
        // The superclass writes the extracted string directly; we verify that the ID appears in the output.
        assertThat(written, containsString("Europe/Paris"));
    }
}
