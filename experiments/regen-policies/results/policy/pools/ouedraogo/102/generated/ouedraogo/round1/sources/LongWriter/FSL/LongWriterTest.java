package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LongWriterTest {

    /** Simple concrete implementation of {@link WriteOptions} used only for the
     *  {@code isWriteLongsAsStrings()} flag required by {@link LongWriter}. */
    private static final class SimpleWriteOptions implements WriteOptions {
        private final boolean writeLongsAsStrings;

        SimpleWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }

        // If the real {@code WriteOptions} interface contains additional abstract
        // methods, they can be given default (no‑op) implementations here.  For the
        // purpose of these tests only {@code isWriteLongsAsStrings()} is required.
    }

    /** Minimal concrete implementation of {@link WriterContext}. Only the
     *  {@link #getWriteOptions()} method is needed for the tests. */
    private static final class SimpleWriterContext implements WriterContext {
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
            // No‑op: not used in these tests
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // No‑op: not used in these tests
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            // Returning an immutable empty map is sufficient for the current tests.
            return Collections.emptyMap();
        }
    }

    @Test
    public void writePrimitiveForm_WritesLongAsQuotedString_WhenOptionEnabled() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        StringWriter output = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(true));
        Long value = 123456789L;

        // Act
        writer.writePrimitiveForm(value, output, ctx);

        // Assert
        assertEquals("\"123456789\"", output.toString());
    }

    @Test
    public void writePrimitiveForm_WritesLongAsNumber_WhenOptionDisabled() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        StringWriter output = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(false));
        Long value = -987654321L;

        // Act
        writer.writePrimitiveForm(value, output, ctx);

        // Assert
        assertEquals("-987654321", output.toString());
    }

    @Test
    public void writePrimitiveForm_HandlesZeroAndMaxValue() throws IOException {
        // Zero case (option enabled)
        StringWriter outZero = new StringWriter();
        WriterContext ctxZero = new SimpleWriterContext(new SimpleWriteOptions(true));
        new LongWriter().writePrimitiveForm(0L, outZero, ctxZero);
        assertEquals("\"0\"", outZero.toString());

        // Max long case (option disabled)
        StringWriter outMax = new StringWriter();
        WriterContext ctxMax = new SimpleWriterContext(new SimpleWriteOptions(false));
        new LongWriter().writePrimitiveForm(Long.MAX_VALUE, outMax, ctxMax);
        assertEquals(Long.toString(Long.MAX_VALUE), outMax.toString());
    }
}
