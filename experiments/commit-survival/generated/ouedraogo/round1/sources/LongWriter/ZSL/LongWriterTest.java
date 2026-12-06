package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

import static org.junit.Assert.*;

public class LongWriterTest {

    /**
     * Minimal {@link WriteOptions} implementation that allows us to control the
     * value returned by {@code isWriteLongsAsStrings()}.
     */
    private static class TestWriteOptions extends WriteOptions {
        private final boolean writeLongsAsStrings;

        TestWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }
    }

    /**
     * Minimal {@link WriterContext} implementation required for the tests.
     * All methods except {@link #getWriteOptions()} throw {@link UnsupportedOperationException}
     * because they are not exercised by {@code LongWriter.writePrimitiveForm}.
     */
    private static class TestWriterContext implements WriterContext {
        private final WriteOptions options;

        TestWriterContext(WriteOptions options) {
            this.options = options;
        }

        @Override
        public WriteOptions getWriteOptions() {
            return options;
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    private final LongWriter writer = new LongWriter();

    @Test
    public void writePrimitiveForm_WritesLongAsStringWhenOptionEnabled() throws IOException {
        // Arrange
        long value = 123456789L;
        StringWriter out = new StringWriter();
        WriterContext ctx = new TestWriterContext(new TestWriteOptions(true));

        // Act
        writer.writePrimitiveForm(value, out, ctx);

        // Assert
        assertEquals("\"123456789\"", out.toString());
    }

    @Test
    public void writePrimitiveForm_WritesLongAsNumberWhenOptionDisabled() throws IOException {
        // Arrange
        Long value = -42L;
        StringWriter out = new StringWriter();
        WriterContext ctx = new TestWriterContext(new TestWriteOptions(false));

        // Act
        writer.writePrimitiveForm(value, out, ctx);

        // Assert
        assertEquals("-42", out.toString());
    }

    @Test
    public void writePrimitiveForm_HandlesZeroCorrectly() throws IOException {
        // Arrange
        Long value = 0L;
        StringWriter out = new StringWriter();
        WriterContext ctx = new TestWriterContext(new TestWriteOptions(false));

        // Act
        writer.writePrimitiveForm(value, out, ctx);

        // Assert
        assertEquals("0", out.toString());
    }

    @Test
    public void writePrimitiveForm_HandlesMaxLongWhenStringOptionEnabled() throws IOException {
        // Arrange
        Long value = Long.MAX_VALUE;
        StringWriter out = new StringWriter();
        WriterContext ctx = new TestWriterContext(new TestWriteOptions(true));

        // Act
        writer.writePrimitiveForm(value, out, ctx);

        // Assert
        assertEquals("\"" + Long.MAX_VALUE + "\"", out.toString());
    }

    @Test(expected = ClassCastException.class)
    public void writePrimitiveForm_ThrowsWhenObjectIsNotLong() throws IOException {
        // Arrange
        String notALong = "not a long";
        StringWriter out = new StringWriter();
        WriterContext ctx = new TestWriterContext(new TestWriteOptions(false));

        // Act
        writer.writePrimitiveForm(notALong, out, ctx);

        // Exception is expected; no further assertions.
    }
}
