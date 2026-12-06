package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.time.Period;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for {@link PeriodWriter}. The tests cover:
 * <ul>
 *   <li>Normal operation – a {@link Period} is correctly converted to its JSON string form.</li>
 *   <li>Edge case – {@link Period#ZERO} is handled.</li>
 *   <li>Error handling – passing an object of the wrong type or {@code null} results in the expected exceptions.</li>
 *   <li>Behaviour of the supplied {@link WriterContext} – a minimal stub is used because the writer does not rely on it.</li>
 * </ul>
 */
public class PeriodWriterTest {

    /**
     * Minimal {@link WriterContext} implementation required by {@link PeriodWriter#writePrimitiveForm}.
     * All methods are no‑ops or return empty/default values because {@code PeriodWriter}
     * does not interact with the context.
     */
    private static class DummyWriterContext implements WriterContext {
        @Override
        public WriteOptions getWriteOptions() {
            return null;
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

    private final WriterContext dummyContext = new DummyWriterContext();

    /**
     * Verifies that a typical {@link Period} is written as a JSON string
     * using {@link JsonWriter#writeBasicString}.
     */
    @Test
    public void testWritePrimitiveForm_WritesCorrectJsonString() throws IOException {
        Period period = Period.of(2, 5, 10);               // "P2Y5M10D"
        Writer output = new StringWriter();

        PeriodWriter writer = new PeriodWriter();
        writer.writePrimitiveForm(period, output, dummyContext);

        assertEquals("\"P2Y5M10D\"", output.toString());
    }

    /**
     * Edge case: {@link Period#ZERO} should be written as the JSON string "P0D".
     */
    @Test
    public void testWritePrimitiveForm_ZeroPeriod() throws IOException {
        Period zero = Period.ZERO;                         // "P0D"
        Writer output = new StringWriter();

        new PeriodWriter().writePrimitiveForm(zero, output, dummyContext);

        assertEquals("\"P0D\"", output.toString());
    }

    /**
     * Passing an object that is not a {@link Period} must result in a {@link ClassCastException},
     * because the implementation casts the argument without checking.
     */
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_InvalidObjectThrowsClassCastException() throws IOException {
        new PeriodWriter().writePrimitiveForm(Integer.valueOf(42), new StringWriter(), dummyContext);
    }

    /**
     * Passing {@code null} as the value to be written causes a {@link NullPointerException}
     * when the implementation attempts to invoke {@code toString()} on the casted {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullValueThrowsNullPointerException() throws IOException {
        new PeriodWriter().writePrimitiveForm(null, new StringWriter(), dummyContext);
    }

    /**
     * The writer supplied to {@code writePrimitiveForm} must remain open after the call.
     * This test confirms that the writer can still be used (e.g., appending more data)
     * after the period has been written.
     */
    @Test
    public void testWritePrimitiveForm_DoesNotCloseWriter() throws IOException {
        Period period = Period.of(1, 0, 0);               // "P1Y"
        StringWriter output = new StringWriter();

        new PeriodWriter().writePrimitiveForm(period, output, dummyContext);
        // Write additional characters after the period has been serialized.
        output.append("extra");

        assertEquals("\"P1Y\"extra", output.toString());
    }
}
