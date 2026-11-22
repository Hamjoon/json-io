package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link LongWriter}.
 *
 * Public methods extracted from {@code LongWriter}:
 * <ul>
 *   <li>void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException</li>
 * </ul>
 *
 * The tests cover normal behaviour, edge‑cases and exception handling.
 */
public class LongWriterTest {

    /** Simple {@link WriteOptions} implementation used for testing. */
    private static class TestWriteOptions implements WriteOptions {
        private final boolean writeLongsAsStrings;

        TestWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }
    }

    /** Simple {@link WriterContext} implementation used for testing. */
    private static class TestWriterContext implements WriterContext {
        private final WriteOptions options;

        TestWriterContext(WriteOptions options) {
            this.options = options;
        }

        @Override
        public WriteOptions getWriteOptions() {
            return options;
        }

        // The remaining methods are not needed for the current tests.
        @Override public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {}
        @Override public void writeImpl(Object obj, boolean showType) throws IOException {}
        @Override public Map<Object, Long> getObjsReferenced() { return null; }
    }

    /** Writer that deliberately throws an {@link IOException} on any write attempt. */
    private static class FailingWriter extends Writer {
        @Override public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced failure");
        }
        @Override public void flush() throws IOException {}
        @Override public void close() throws IOException {}
    }

    private final LongWriter longWriter = new LongWriter();

    /*** Basic functionality: write as string when option is enabled. */
    @Test
    public void testWritePrimitiveForm_WritesLongAsQuotedString_WhenOptionEnabled() throws IOException {
        WriteOptions options = new TestWriteOptions(true); // writeLongsAsStrings = true
        WriterContext context = new TestWriterContext(options);
        StringWriter out = new StringWriter();

        Long value = 123456789L;
        longWriter.writePrimitiveForm(value, out, context);

        assertEquals("\"123456789\"", out.toString());
    }

    /*** Basic functionality: write as plain number when option is disabled. */
    @Test
    public void testWritePrimitiveForm_WritesLongAsPlainNumber_WhenOptionDisabled() throws IOException {
        WriteOptions options = new TestWriteOptions(false); // writeLongsAsStrings = false
        WriterContext context = new TestWriterContext(options);
        StringWriter out = new StringWriter();

        Long value = 42L;
        longWriter.writePrimitiveForm(value, out, context);

        assertEquals("42", out.toString());
    }

    /*** Edge case: null object should result in NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullObject_ThrowsNullPointerException() throws IOException {
        WriteOptions options = new TestWriteOptions(false);
        WriterContext context = new TestWriterContext(options);
        StringWriter out = new StringWriter();

        longWriter.writePrimitiveForm(null, out, context);
    }

    /*** Edge case: non‑Long object when option is enabled should cause ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_NonLongObject_WithStringOption_ThrowsClassCastException() throws IOException {
        WriteOptions options = new TestWriteOptions(true);
        WriterContext context = new TestWriterContext(options);
        StringWriter out = new StringWriter();

        Integer notALong = 100;
        longWriter.writePrimitiveForm(notALong, out, context);
    }

    /*** Edge case: non‑Long object when option is disabled should also cause ClassCastException
     * (because the method still casts to long before calling toString). */
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_NonLongObject_WithoutStringOption_ThrowsClassCastException() throws IOException {
        WriteOptions options = new TestWriteOptions(false);
        WriterContext context = new TestWriterContext(options);
        StringWriter out = new StringWriter();

        Double notALong = 3.14;
        longWriter.writePrimitiveForm(notALong, out, context);
    }

    /*** Exception propagation: IOException from the underlying Writer must be re‑thrown. */
    @Test(expected = IOException.class)
    public void testWritePrimitiveForm_IOExceptionFromWriter_IsPropagated() throws IOException {
        WriteOptions options = new TestWriteOptions(false);
        WriterContext context = new TestWriterContext(options);
        Writer failingWriter = new FailingWriter();

        Long value = 1L;
        longWriter.writePrimitiveForm(value, failingWriter, context);
    }
}
