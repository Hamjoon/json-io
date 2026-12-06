package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.time.Period;

import static org.junit.Assert.*;

public class PeriodWriterTest {

    /**
     * Helper that creates a JsonWriter suitable as a WriterContext.
     */
    private static WriterContext createWriterContext() {
        // JsonWriter implements WriterContext and has a constructor that only needs an OutputStream.
        // The actual output stream is irrelevant for the tests that only need the context object.
        return new JsonWriter(new ByteArrayOutputStream());
    }

    @Test
    public void writePrimitiveForm_writesCorrectJsonString_forPositivePeriod() throws IOException {
        Period period = Period.of(1, 2, 3); // P1Y2M3D
        StringWriter out = new StringWriter();
        WriterContext ctx = createWriterContext();

        new PeriodWriter().writePrimitiveForm(period, out, ctx);

        // JsonWriter.writeBasicString surrounds the string with double quotes.
        assertEquals("\"P1Y2M3D\"", out.toString());
    }

    @Test
    public void writePrimitiveForm_writesCorrectJsonString_forZeroPeriod() throws IOException {
        Period period = Period.of(0, 0, 0); // P0D
        StringWriter out = new StringWriter();
        WriterContext ctx = createWriterContext();

        new PeriodWriter().writePrimitiveForm(period, out, ctx);

        assertEquals("\"P0D\"", out.toString());
    }

    @Test
    public void writePrimitiveForm_writesCorrectJsonString_forNegativePeriod() throws IOException {
        Period period = Period.of(-5, -4, -3); // P-5Y-4M-3D
        StringWriter out = new StringWriter();
        WriterContext ctx = createWriterContext();

        new PeriodWriter().writePrimitiveForm(period, out, ctx);

        assertEquals("\"P-5Y-4M-3D\"", out.toString());
    }

    @Test
    public void writePrimitiveForm_throwsNullPointerException_whenPeriodIsNull() {
        StringWriter out = new StringWriter();
        WriterContext ctx = createWriterContext();

        try {
            new PeriodWriter().writePrimitiveForm(null, out, ctx);
            fail("Expected NullPointerException when passing null Period");
        } catch (NullPointerException e) {
            // Expected – the cast (Period) null triggers NPE inside the method.
        } catch (IOException e) {
            fail("Unexpected IOException: " + e.getMessage());
        }
    }

    @Test
    public void extractString_returnsPeriodToString() {
        Period period = Period.of(2, 0, 15); // P2Y15D
        PeriodWriter writer = new PeriodWriter();

        String extracted = writer.extractString(period);
        assertEquals(period.toString(), extracted);
    }

    @Test
    public void extractString_handlesNullGracefully() {
        PeriodWriter writer = new PeriodWriter();

        // According to the contract of PrimitiveUtf8StringWriter, extractString may return null
        // when the supplied object is null. The exact behaviour is not defined in this library,
        // but we can assert that it does not throw an exception.
        String result = writer.extractString(null);
        assertNull(result);
    }
}
