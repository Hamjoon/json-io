package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class LongWriterTest {

    /** Simple concrete WriteOptions implementation used only for the tests. */
    private static class SimpleWriteOptions implements WriteOptions {
        private final boolean writeLongsAsStrings;

        SimpleWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }

        // The remaining methods of WriteOptions (if any) are not required for these tests.
    }

    /** Simple concrete WriterContext implementation used only for the tests. */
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
            // No‑op for this test – LongWriter does not invoke this method.
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // No‑op for this test – LongWriter does not invoke this method.
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            // Returning an empty map is sufficient for these tests.
            return Collections.emptyMap();
        }
    }

    /** Helper that runs LongWriter.writePrimitiveForm and returns the produced string. */
    private String writeLong(Object value, boolean asString) throws IOException {
        LongWriter writer = new LongWriter();
        StringWriter sw = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(asString));
        writer.writePrimitiveForm(value, sw, ctx);
        return sw.toString();
    }

    /** Verify that when the option *writeLongsAsStrings* is true the output is quoted. */
    @Test
    public void testWritePrimitiveFormWritesLongAsQuotedString() throws IOException {
        Long max = Long.MAX_VALUE;
        String result = writeLong(max, true);
        assertEquals('"' + max.toString() + '"', result);
    }

    /** Verify that when the option *writeLongsAsStrings* is false the output is the plain number. */
    @Test
    public void testWritePrimitiveFormWritesLongAsNumber() throws IOException {
        Long min = Long.MIN_VALUE;
        String result = writeLong(min, false);
        assertEquals(min.toString(), result);
    }

    /** Verify handling of typical edge values: zero, positive and negative numbers. */
    @Test
    public void testWritePrimitiveFormVariousValues() throws IOException {
        // zero as quoted string
        assertEquals("\"0\"", writeLong(0L, true));

        // positive number as plain numeric form
        assertEquals("12345", writeLong(12345L, false));

        // negative number as quoted string
        assertEquals("\"-9876\"", writeLong(-9876L, true));
    }

    /** Ensure that a non‑Long object results in a ClassCastException (the method casts to long). */
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveFormWithInvalidObjectThrows() throws IOException {
        // Passing a String instead of a Long should cause a cast failure.
        writeLong("not a long", true);
    }
}
