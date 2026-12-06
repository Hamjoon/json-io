package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.time.Period;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class PeriodWriterTest {

    /** Simple concrete implementation of {@link WriterContext} used only for the tests.
     *  The methods are not required for the behavior of {@link PeriodWriter#writePrimitiveForm},
     *  so they are implemented as no‑ops or return minimal values. */
    private static class SimpleWriterContext implements WriterContext {
        @Override
        public WriteOptions getWriteOptions() {
            return null; // not needed for the current tests
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // no‑op
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // no‑op
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            return Collections.emptyMap();
        }
    }

    /** Helper that runs {@link PeriodWriter#writePrimitiveForm} and returns the raw writer content. */
    private String writePeriod(Period period) throws IOException {
        PeriodWriter writer = new PeriodWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = new SimpleWriterContext();
        writer.writePrimitiveForm(period, out, ctx);
        return out.toString();
    }

    @Test
    public void testWritePrimitiveFormWritesCorrectString() throws IOException {
        // Period: 1 year, 2 months, 3 days -> ISO‑8601 string "P1Y2M3D"
        Period p = Period.of(1, 2, 3);
        String result = writePeriod(p);
        // JsonWriter.writeBasicString surrounds the value with double quotes
        assertEquals("\"P1Y2M3D\"", result);
    }

    @Test
    public void testWritePrimitiveFormZeroPeriod() throws IOException {
        // Zero period is represented as "P0D"
        Period zero = Period.ofDays(0);
        String result = writePeriod(zero);
        assertEquals("\"P0D\"", result);
    }

    @Test
    public void testWritePrimitiveFormNegativeValues() throws IOException {
        // Negative values are allowed; toString produces e.g. "P-1Y-2M-3D"
        Period negative = Period.of(-1, -2, -3);
        String result = writePeriod(negative);
        assertEquals("\"P-1Y-2M-3D\"", result);
    }

    @Test
    public void testWritePrimitiveFormWithOnlyMonths() throws IOException {
        // Only months -> "P2M"
        Period monthsOnly = Period.ofMonths(2);
        String result = writePeriod(monthsOnly);
        assertEquals("\"P2M\"", result);
    }

    @Test
    public void testWritePrimitiveFormWithOnlyYears() throws IOException {
        // Only years -> "P5Y"
        Period yearsOnly = Period.ofYears(5);
        String result = writePeriod(yearsOnly);
        assertEquals("\"P5Y\"", result);
    }

    @Test
    public void testWritePrimitiveFormWithOnlyDays() throws IOException {
        // Only days -> "P10D"
        Period daysOnly = Period.ofDays(10);
        String result = writePeriod(daysOnly);
        assertEquals("\"P10D\"", result);
    }

    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveFormNullPeriodThrows() throws IOException {
        // Passing null should result in a NullPointerException when the method attempts to cast.
        writePeriod(null);
    }

    @Test
    public void testWriterContextIsIgnored() throws IOException {
        // Verify that the WriterContext implementation does not affect the output.
        Period p = Period.of(0, 1, 0);
        PeriodWriter writer = new PeriodWriter();
        StringWriter out = new StringWriter();

        // Use a custom WriterContext that throws if any of its methods are called.
        WriterContext hostileContext = new WriterContext() {
            @Override public WriteOptions getWriteOptions() { throw new AssertionError("Unexpected call"); }
            @Override public void writeObject(Object obj, boolean showType, boolean bodyOnly) { throw new AssertionError("Unexpected call"); }
            @Override public void writeImpl(Object obj, boolean showType) { throw new AssertionError("Unexpected call"); }
            @Override public Map<Object, Long> getObjsReferenced() { throw new AssertionError("Unexpected call"); }
        };

        writer.writePrimitiveForm(p, out, hostileContext);
        // The method should succeed and produce the correct JSON string.
        assertEquals("\"P1M\"", out.toString());
    }
}
