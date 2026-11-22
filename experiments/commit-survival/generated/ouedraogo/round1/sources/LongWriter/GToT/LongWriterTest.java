package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link LongWriter}.
 *
 * <p>This file follows the multi‑expert workflow described in the prompt:
 * <ol>
 *   <li>List public methods of {@code LongWriter} (including inherited ones).</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑cases / exception scenarios.</li>
 *   <li>Add dedicated tests for those scenarios.</li>
 *   <li>Merge everything into a single test class.</li>
 * </ol>
 *
 * <p>Only the APIs that appear in the supplied source code or the
 * dependency signatures are used.  No external mocking frameworks are
 * employed – simple stub implementations of {@link WriteOptions} and
 * {@link WriterContext} are provided inside this test class.
 */
public class LongWriterTest {

    /* --------------------------------------------------------------------
     *  Stub implementations for library interfaces (allowed – they are
     *  concrete classes that implement the interfaces, not mocks or
     *  subclasses of abstract library types).
     * -------------------------------------------------------------------- */

    /** Minimal {@link WriteOptions} implementation used for tests. */
    private static class SimpleWriteOptions implements WriteOptions {
        private final boolean writeLongsAsStrings;

        SimpleWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }
    }

    /** Minimal {@link WriterContext} implementation used for tests. */
    private static class SimpleWriterContext implements WriterContext {
        private final WriteOptions options;

        SimpleWriterContext(WriteOptions options) {
            this.options = options;
        }

        @Override
        public WriteOptions getWriteOptions() {
            return options;
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // No‑op for our test scenarios.
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // No‑op for our test scenarios.
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            return Collections.emptyMap();
        }
    }

    /* --------------------------------------------------------------------
     *  Public methods of LongWriter (including inherited ones)
     *
     *  1. void writePrimitiveForm(Object o, Writer output, WriterContext context)
     *       throws IOException               // declared in LongWriter
     *
     *  Inherited from Writers.PrimitiveTypeWriter (via JsonClassWriter):
     *  2. void write(Object obj, boolean showType, Writer output, WriterContext context)
     *       throws IOException
     *  3. boolean hasPrimitiveForm(WriterContext writerContext)
     *  4. protected String getKey()
     *
     *  Only method (1) has concrete behaviour in LongWriter, so the test
     *  suite concentrates on it.  The inherited methods delegate to the
     *  default implementations in the interface and are not overridden,
     *  therefore they are not exercised here.
     * -------------------------------------------------------------------- */

    private final LongWriter writer = new LongWriter();

    /* --------------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------------- */

    @Test
    public void writePrimitiveForm_WritesLongAsString_WhenOptionEnabled() throws IOException {
        Long value = 123L;
        Writer out = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(true));

        writer.writePrimitiveForm(value, out, ctx);

        assertEquals("\"123\"", out.toString());
    }

    @Test
    public void writePrimitiveForm_WritesLongAsNumber_WhenOptionDisabled() throws IOException {
        Long value = 456L;
        Writer out = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(value, out, ctx);

        assertEquals("456", out.toString());
    }

    /* --------------------------------------------------------------------
     *  Edge‑case / exception tests
     * -------------------------------------------------------------------- */

    @Test
    public void writePrimitiveForm_WritesNegativeLong() throws IOException {
        Long value = -789L;
        Writer out = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(value, out, ctx);

        assertEquals("-789", out.toString());
    }

    @Test
    public void writePrimitiveForm_WritesLongMaxValue() throws IOException {
        Long value = Long.MAX_VALUE;
        Writer out = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(value, out, ctx);

        assertEquals(Long.toString(Long.MAX_VALUE), out.toString());
    }

    @Test
    public void writePrimitiveForm_WritesLongMinValue_AsStringOption() throws IOException {
        Long value = Long.MIN_VALUE;
        Writer out = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(true));

        writer.writePrimitiveForm(value, out, ctx);

        assertEquals("\"" + Long.MIN_VALUE + "\"", out.toString());
    }

    @Test(expected = ClassCastException.class)
    public void writePrimitiveForm_ThrowsClassCastException_WhenObjectNotLong() throws IOException {
        // Passing a String instead of a Long triggers the cast (long)o to fail.
        String notALong = "not a long";
        Writer out = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(notALong, out, ctx);
    }

    @Test(expected = NullPointerException.class)
    public void writePrimitiveForm_ThrowsNullPointerException_WhenObjectIsNull() throws IOException {
        Writer out = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(null, out, ctx);
    }

    /** Writer that always throws IOException on write – used to verify
     *  that the IOException from the underlying Writer propagates out of
     *  {@code writePrimitiveForm}. */
    private static class FailingWriter extends Writer {
        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public void flush() throws IOException {
            // no‑op
        }

        @Override
        public void close() throws IOException {
            // no‑op
        }
    }

    @Test(expected = IOException.class)
    public void writePrimitiveForm_PropagatesIOException_FromWriter() throws IOException {
        Long value = 42L;
        Writer out = new FailingWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(value, out, ctx);
    }
}
