package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.time.Duration;

import static org.junit.Assert.*;

public class DurationWriterTest {

    /**
     * Helper that invokes {@link DurationWriter#writePrimitiveForm(Object, java.io.Writer, WriterContext)}
     * and returns the raw string that was written to the supplied {@link StringWriter}.
     */
    private static String writeDuration(Duration duration, WriterContext ctx) throws IOException {
        DurationWriter writer = new DurationWriter();
        StringWriter sw = new StringWriter();
        writer.writePrimitiveForm(duration, sw, ctx);
        return sw.toString();
    }

    @Test
    public void writePrimitiveForm_writesSimpleDuration() throws IOException {
        String json = writeDuration(Duration.ofSeconds(5), null);
        // Duration.toString() => "PT5S", JsonWriter.writeJsonUtf8String adds surrounding quotes.
        assertEquals("\"PT5S\"", json);
    }

    @Test
    public void writePrimitiveForm_writesZeroDuration() throws IOException {
        String json = writeDuration(Duration.ZERO, null);
        assertEquals("\"PT0S\"", json);
    }

    @Test
    public void writePrimitiveForm_writesNegativeDuration() throws IOException {
        String json = writeDuration(Duration.ofSeconds(-10), null);
        // Negative Duration string representation is "-PT10S"
        assertEquals("\"-PT10S\"", json);
    }

    @Test
    public void writePrimitiveForm_writesComplexDuration() throws IOException {
        Duration complex = Duration.ofDays(1)
                                   .plusHours(2)
                                   .plusMinutes(3)
                                   .plusSeconds(4)
                                   .plusNanos(5);
        // Expected ISO‑8601 representation: PT26H3M4.000000005S
        String json = writeDuration(complex, null);
        assertEquals("\"PT26H3M4.000000005S\"", json);
    }

    @Test
    public void writePrimitiveForm_usesJsonWriterStaticUtility() throws IOException {
        // Verify that the static utility actually writes a JSON string (quotes + escaping).
        // Use a duration that contains a backslash when rendered – not possible for Duration,
        // so we instead verify that the writer writes *exactly* what JsonWriter.writeJsonUtf8String would.
        StringWriter sw = new StringWriter();
        JsonWriter.writeJsonUtf8String(sw, "PT1S");
        assertEquals("\"PT1S\"", sw.toString());

        // Now let DurationWriter produce the same output.
        String json = writeDuration(Duration.ofSeconds(1), null);
        assertEquals(sw.toString(), json);
    }

    @Test(expected = NullPointerException.class)
    public void writePrimitiveForm_nullDuration_throwsNPE() throws IOException {
        // The implementation casts the object to Duration without a null check.
        writeDuration(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void writePrimitiveForm_wrongObjectType_throwsClassCastException() throws IOException {
        // Passing a non‑Duration object should cause a ClassCastException.
        DurationWriter writer = new DurationWriter();
        StringWriter sw = new StringWriter();
        writer.writePrimitiveForm("not a duration", sw, null);
    }

    @Test
    public void durationWriter_isInstanceOfPrimitiveUtf8StringWriter() {
        DurationWriter writer = new DurationWriter();
        assertTrue(writer instanceof Writers.PrimitiveUtf8StringWriter);
    }

    @Test
    public void extractString_returnsDurationString() {
        // PrimitiveUtf8StringWriter provides an extractString implementation that simply
        // calls toString() on the object. Verify that behaviour for Duration.
        Duration d = Duration.ofMinutes(3);
        DurationWriter writer = new DurationWriter();
        String extracted = writer.extractString(d);
        assertEquals(d.toString(), extracted);
    }
}
