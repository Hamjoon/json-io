package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LongWriterTest {

    /**
     * Simple implementation of {@link WriteOptions} that only exposes the
     * {@code writeLongsAsStrings} flag required by {@link LongWriter}.
     */
    private static class SimpleWriteOptions implements WriteOptions {
        private final boolean writeLongsAsStrings;

        SimpleWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }

        // The real WriteOptions interface may contain many other methods.
        // For the purpose of these tests we provide no‑op defaults.
        // If the compiler complains, add empty method bodies here.
    }

    /**
     * Minimal {@link WriterContext} implementation that supplies the
     * {@link SimpleWriteOptions} instance and provides harmless
     * implementations of the other methods.
     */
    private static class SimpleWriterContext implements WriterContext {
        private final WriteOptions writeOptions;

        SimpleWriterContext(WriteOptions writeOptions) {
            this.writeOptions = writeOptions;
        }

        @Override
        public WriteOptions getWriteOptions() {
            return writeOptions;
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // No‑op for these tests.
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // No‑op for these tests.
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            return Collections.emptyMap();
        }
    }

    private WriterContext contextWithOption(boolean writeLongsAsStrings) {
        return new SimpleWriterContext(new SimpleWriteOptions(writeLongsAsStrings));
    }

    @Test
    public void testWritePrimitiveForm_WritesQuotedWhenOptionIsTrue() throws IOException {
        LongWriter writer = new LongWriter();
        Writer out = new StringWriter();
        WriterContext ctx = contextWithOption(true);

        writer.writePrimitiveForm(Long.valueOf(42L), out, ctx);
        assertEquals("\"42\"", out.toString());
    }

    @Test
    public void testWritePrimitiveForm_WritesPlainWhenOptionIsFalse() throws IOException {
        LongWriter writer = new LongWriter();
        Writer out = new StringWriter();
        WriterContext ctx = contextWithOption(false);

        writer.writePrimitiveForm(Long.valueOf(42L), out, ctx);
        assertEquals("42", out.toString());
    }

    @Test
    public void testWritePrimitiveForm_WritesLongMaxValue_AsQuoted() throws IOException {
        LongWriter writer = new LongWriter();
        Writer out = new StringWriter();
        WriterContext ctx = contextWithOption(true);

        writer.writePrimitiveForm(Long.MAX_VALUE, out, ctx);
        assertEquals("\"" + Long.MAX_VALUE + "\"", out.toString());
    }

    @Test
    public void testWritePrimitiveForm_WritesLongMinValue_AsPlain() throws IOException {
        LongWriter writer = new LongWriter();
        Writer out = new StringWriter();
        WriterContext ctx = contextWithOption(false);

        writer.writePrimitiveForm(Long.MIN_VALUE, out, ctx);
        assertEquals(Long.toString(Long.MIN_VALUE), out.toString());
    }

    @Test
    public void testWritePrimitiveForm_ThrowsClassCastException_ForNonLongObject() {
        LongWriter writer = new LongWriter();
        Writer out = new StringWriter();
        WriterContext ctx = contextWithOption(false);

        try {
            writer.writePrimitiveForm(Integer.valueOf(1), out, ctx);
            fail("Expected ClassCastException when passing non‑Long object");
        } catch (ClassCastException e) {
            // expected – the implementation casts directly to (long)
        } catch (IOException e) {
            fail("Did not expect IOException: " + e.getMessage());
        }
    }

    @Test
    public void testWritePrimitiveForm_ThrowsNullPointerException_WhenObjectIsNull() {
        LongWriter writer = new LongWriter();
        Writer out = new StringWriter();
        WriterContext ctx = contextWithOption(false);

        try {
            writer.writePrimitiveForm(null, out, ctx);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException e) {
            // expected – unboxing null to long triggers NPE
        } catch (IOException e) {
            fail("Did not expect IOException: " + e.getMessage());
        }
    }
}
