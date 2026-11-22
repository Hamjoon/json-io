package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LongWriterTest {

    /** Simple stub for {@link WriteOptions} that only implements the
     *  {@code isWriteLongsAsStrings()} method used by {@link LongWriter}. */
    private static class StubWriteOptions implements WriteOptions {
        private final boolean writeLongsAsStrings;

        StubWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }

        // If the real interface adds other abstract methods in the future,
        // they can be given trivial implementations here.
    }

    /** Minimal {@link WriterContext} implementation that returns a stub
     *  {@link WriteOptions}. All other methods throw {@link UnsupportedOperationException}
     *  because they are not needed for the tests of {@link LongWriter}. */
    private static class StubWriterContext implements WriterContext {
        private final WriteOptions options;

        StubWriterContext(WriteOptions options) {
            this.options = options;
        }

        @Override
        public WriteOptions getWriteOptions() {
            return options;
        }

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
            return new HashMap<>();
        }
    }

    @Test
    public void writePrimitiveForm_WritesQuotedStringWhenOptionEnabled() throws IOException {
        LongWriter writer = new LongWriter();
        WriteOptions opts = new StubWriteOptions(true); // write longs as strings
        WriterContext ctx = new StubWriterContext(opts);
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(123L, out, ctx);

        assertEquals("\"123\"", out.toString());
    }

    @Test
    public void writePrimitiveForm_WritesPlainNumberWhenOptionDisabled() throws IOException {
        LongWriter writer = new LongWriter();
        WriteOptions opts = new StubWriteOptions(false); // write longs as numbers
        WriterContext ctx = new StubWriterContext(opts);
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(456L, out, ctx);

        assertEquals("456", out.toString());
    }

    @Test(expected = ClassCastException.class)
    public void writePrimitiveForm_WithNonLongObjectThrowsClassCastException() throws IOException {
        LongWriter writer = new LongWriter();
        WriteOptions opts = new StubWriteOptions(false);
        WriterContext ctx = new StubWriterContext(opts);
        StringWriter out = new StringWriter();

        // Passing an Integer instead of a Long forces the cast (long) o to fail.
        writer.writePrimitiveForm(Integer.valueOf(10), out, ctx);
    }

    @Test(expected = NullPointerException.class)
    public void writePrimitiveForm_WithNullObjectThrowsNullPointerException() throws IOException {
        LongWriter writer = new LongWriter();
        WriteOptions opts = new StubWriteOptions(false);
        WriterContext ctx = new StubWriterContext(opts);
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(null, out, ctx);
    }
}
