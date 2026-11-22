package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LongWriter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal behaviour when {@code WriteOptions.isWriteLongsAsStrings()}
 *       is {@code false} – the raw numeric value is written.</li>
 *   <li>Behaviour when the option is {@code true} – the numeric value is wrapped
 *       in JSON string quotes.</li>
 *   <li>Edge‑case numeric values (zero, negative, {@link Long#MAX_VALUE},
 *       {@link Long#MIN_VALUE}).</li>
 *   <li>Error scenarios:
 *       <ul>
 *         <li>Passing a non‑Long object (expect {@link ClassCastException}).</li>
 *         <li>Passing {@code null} as the value (expect {@link NullPointerException}).</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * <p>Only concrete classes from the public API are instantiated.
 * No mocking frameworks are used; simple anonymous / inner classes implement the
 * required {@link WriterContext} and {@link WriteOptions} contracts.
 */
public class LongWriterTest {

    /** Simple concrete {@link WriteOptions} that allows us to toggle the flag. */
    private static final class SimpleWriteOptions extends WriteOptions {
        private final boolean writeLongsAsStrings;

        SimpleWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }
    }

    /** Minimal {@link WriterContext} implementation needed for the tests. */
    private static final class SimpleWriterContext implements WriterContext {
        private final WriteOptions options;

        SimpleWriterContext(WriteOptions options) {
            this.options = options;
        }

        @Override
        public WriteOptions getWriteOptions() {
            return options;
        }

        // The remaining methods are not used by LongWriter; they throw to surface
        // unexpected calls during test development.
        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            throw new UnsupportedOperationException("Not required for LongWriter tests");
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            throw new UnsupportedOperationException("Not required for LongWriter tests");
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            throw new UnsupportedOperationException("Not required for LongWriter tests");
        }
    }

    /** Helper that builds a context with the desired flag value. */
    private static WriterContext contextWithOption(boolean writeLongsAsStrings) {
        return new SimpleWriterContext(new SimpleWriteOptions(writeLongsAsStrings));
    }

    /** Helper that runs the writer and returns the resulting string. */
    private static String writeLong(Long value, boolean writeAsString) throws IOException {
        LongWriter writer = new LongWriter();
        StringWriter output = new StringWriter();
        writer.writePrimitiveForm(value, output, contextWithOption(writeAsString));
        return output.toString();
    }

    /* --------------------------------------------------------------------- *
     *  Normal behaviour tests
     * --------------------------------------------------------------------- */

    @Test
    public void writePrimitiveForm_writesNumericWhenOptionDisabled() throws IOException {
        String result = writeLong(12345L, false);
        assertEquals("12345", result);
    }

    @Test
    public void writePrimitiveForm_writesQuotedStringWhenOptionEnabled() throws IOException {
        String result = writeLong(12345L, true);
        assertEquals("\"12345\"", result);
    }

    @Test
    public void writePrimitiveForm_handlesZero() throws IOException {
        assertEquals("0", writeLong(0L, false));
        assertEquals("\"0\"", writeLong(0L, true));
    }

    @Test
    public void writePrimitiveForm_handlesNegativeValue() throws IOException {
        assertEquals("-9876", writeLong(-9876L, false));
        assertEquals("\"-9876\"", writeLong(-9876L, true));
    }

    @Test
    public void writePrimitiveForm_handlesLongMaxValue() throws IOException {
        assertEquals(Long.toString(Long.MAX_VALUE), writeLong(Long.MAX_VALUE, false));
        assertEquals("\"" + Long.MAX_VALUE + "\"", writeLong(Long.MAX_VALUE, true));
    }

    @Test
    public void writePrimitiveForm_handlesLongMinValue() throws IOException {
        assertEquals(Long.toString(Long.MIN_VALUE), writeLong(Long.MIN_VALUE, false));
        assertEquals("\"" + Long.MIN_VALUE + "\"", writeLong(Long.MIN_VALUE, true));
    }

    /* --------------------------------------------------------------------- *
     *  Error scenario tests
     * --------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void writePrimitiveForm_throwsWhenObjectIsNotLong() throws IOException {
        LongWriter writer = new LongWriter();
        StringWriter output = new StringWriter();
        // Passing an Integer should cause a ClassCastException when cast to long.
        writer.writePrimitiveForm(Integer.valueOf(10), output, contextWithOption(false));
    }

    @Test(expected = NullPointerException.class)
    public void writePrimitiveForm_throwsWhenObjectIsNull() throws IOException {
        LongWriter writer = new LongWriter();
        StringWriter output = new StringWriter();
        // The cast (long) null triggers NullPointerException.
        writer.writePrimitiveForm(null, output, contextWithOption(false));
    }
}
