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
     * List of public methods in {@link PeriodWriter}
     *
     * <ul>
     *   <li>void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException</li>
     *   <li>String extractString(Object o)</li>
     * </ul>
     */

    /**
     * Basic functionality test – a normal Period is written as a JSON string.
     */
    @Test
    public void testWritePrimitiveForm_NormalPeriod() throws IOException {
        PeriodWriter writer = new PeriodWriter();
        Period period = Period.of(1, 2, 3); // P1Y2M3D

        StringWriter out = new StringWriter();

        // JsonWriter implements WriterContext and can be used directly.
        WriterContext ctx = new JsonWriter(new ByteArrayOutputStream());

        writer.writePrimitiveForm(period, out, ctx);

        // JsonWriter.writeBasicString surrounds the value with double quotes.
        assertEquals("\"P1Y2M3D\"", out.toString());
    }

    /**
     * Edge case – Period.ZERO should be written as "P0D".
     */
    @Test
    public void testWritePrimitiveForm_ZeroPeriod() throws IOException {
        PeriodWriter writer = new PeriodWriter();
        Period zero = Period.ZERO; // P0D

        StringWriter out = new StringWriter();
        WriterContext ctx = new JsonWriter(new ByteArrayOutputStream());

        writer.writePrimitiveForm(zero, out, ctx);

        assertEquals("\"P0D\"", out.toString());
    }

    /**
     * Edge case – a Period with negative components.
     */
    @Test
    public void testWritePrimitiveForm_NegativePeriod() throws IOException {
        PeriodWriter writer = new PeriodWriter();
        Period negative = Period.of(-1, -2, -3); // representation like P-1Y-2M-3D

        StringWriter out = new StringWriter();
        WriterContext ctx = new JsonWriter(new ByteArrayOutputStream());

        writer.writePrimitiveForm(negative, out, ctx);

        // The exact string format of a negative period is defined by Period.toString().
        assertEquals("\"" + negative.toString() + "\"", out.toString());
    }

    /**
     * Exception handling – passing {@code null} as the object should result in a NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullObject() throws IOException {
        PeriodWriter writer = new PeriodWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = new JsonWriter(new ByteArrayOutputStream());

        // This call must throw NPE because the implementation casts to Period and dereferences it.
        writer.writePrimitiveForm(null, out, ctx);
    }

    /**
     * Basic test for the inherited {@code extractString} method.
     * The default implementation in PrimitiveUtf8StringWriter returns {@code o.toString()}.
     */
    @Test
    public void testExtractString_NormalPeriod() {
        PeriodWriter writer = new PeriodWriter();
        Period period = Period.of(5, 0, 10); // P5Y10D

        String extracted = writer.extractString(period);
        assertNotNull(extracted);
        assertEquals(period.toString(), extracted);
    }

    /**
     * Edge case – {@code extractString} with {@code null} should return {@code null}
     * (the typical contract of Object.toString() when overridden by the base class).
     */
    @Test
    public void testExtractString_NullObject() {
        PeriodWriter writer = new PeriodWriter();
        String extracted = writer.extractString(null);
        assertNull(extracted);
    }

    /**
     * Verify that {@code writePrimitiveForm} does not close the supplied Writer.
     * The caller remains responsible for closing the writer.
     */
    @Test
    public void testWritePrimitiveForm_DoesNotCloseWriter() throws IOException {
        PeriodWriter writer = new PeriodWriter();
        Period period = Period.ofDays(7); // P7D

        StringWriter out = new StringWriter();
        WriterContext ctx = new JsonWriter(new ByteArrayOutputStream());

        writer.writePrimitiveForm(period, out, ctx);

        // After writing, the StringWriter should still be usable.
        out.append("extra");
        assertTrue(out.toString().endsWith("extra"));
    }

    /**
     * Verify that an IOException thrown by the underlying Writer propagates.
     */
    @Test(expected = IOException.class)
    public void testWritePrimitiveForm_IOExceptionPropagation() throws IOException {
        PeriodWriter writer = new PeriodWriter();
        Period period = Period.ofMonths(3); // P3M

        // Writer that always throws IOException on write
        Writer throwingWriter = new Writer() {
            @Override public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced");
            }
            @Override public void flush() throws IOException {}
            @Override public void close() throws IOException {}
        };

        WriterContext ctx = new JsonWriter(new ByteArrayOutputStream());

        writer.writePrimitiveForm(period, throwingWriter, ctx);
    }
}
