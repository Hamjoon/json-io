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

    /** Simple concrete implementation of WriteOptions used for the tests. */
    private static class TestWriteOptions implements WriteOptions {
        private final boolean writeLongsAsStrings;

        TestWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }

        // The real WriteOptions interface may contain many other methods.
        // For the purpose of these tests we only need the one above.
    }

    /** Minimal concrete implementation of WriterContext required by LongWriter. */
    private static class TestWriterContext implements WriterContext {
        private final WriteOptions writeOptions;

        TestWriterContext(WriteOptions writeOptions) {
            this.writeOptions = writeOptions;
        }

        @Override
        public WriteOptions getWriteOptions() {
            return writeOptions;
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // No‑op for this test – LongWriter does not use this method.
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // No‑op for this test – LongWriter does not use this method.
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            // Return an empty map – not used by LongWriter.
            return Collections.emptyMap();
        }
    }

    /** Helper to execute writePrimitiveForm and return the produced text. */
    private String writeLong(Object value, boolean writeAsString) throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext context = new TestWriterContext(new TestWriteOptions(writeAsString));
        writer.writePrimitiveForm(value, output, context);
        return output.toString();
    }

    /** 1️⃣  When the WriteOptions ask for longs as strings, the writer must wrap the number in quotes. */
    @Test
    public void writePrimitiveForm_WritesQuotedString_WhenOptionEnabled() throws IOException {
        String result = writeLong(123L, true);
        assertEquals("\"123\"", result);
    }

    /** 2️⃣  When the WriteOptions do **not** ask for quoting, the writer must emit the raw numeric representation. */
    @Test
    public void writePrimitiveForm_WritesRawNumber_WhenOptionDisabled() throws IOException {
        String result = writeLong(-9876543210L, false);
        assertEquals("-9876543210", result);
    }

    /** 3️⃣  The writer must correctly handle the smallest and largest long values. */
    @Test
    public void writePrimitiveForm_HandlesBoundaryLongValues() throws IOException {
        assertEquals(Long.toString(Long.MIN_VALUE), writeLong(Long.MIN_VALUE, false));
        assertEquals(Long.toString(Long.MAX_VALUE), writeLong(Long.MAX_VALUE, false));
        assertEquals("\"" + Long.MIN_VALUE + "\"", writeLong(Long.MIN_VALUE, true));
        assertEquals("\"" + Long.MAX_VALUE + "\"", writeLong(Long.MAX_VALUE, true));
    }

    /** 4️⃣  Passing a non‑Long object should result in a ClassCastException because of the cast inside the method. */
    @Test(expected = ClassCastException.class)
    public void writePrimitiveForm_ThrowsClassCastException_ForNonLongObject() throws IOException {
        writeLong(Integer.valueOf(42), false);
    }

    /** 5️⃣  Passing a null reference should result in a NullPointerException when the method attempts the cast. */
    @Test(expected = NullPointerException.class)
    public void writePrimitiveForm_ThrowsNullPointerException_ForNullObject() throws IOException {
        writeLong(null, false);
    }

    /** 6️⃣  Verify that the Writer is actually written to and not left untouched. */
    @Test
    public void writePrimitiveForm_WriterIsPopulated() throws IOException {
        StringWriter writer = new StringWriter();
        LongWriter longWriter = new LongWriter();
        WriterContext ctx = new TestWriterContext(new TestWriteOptions(false));
        longWriter.writePrimitiveForm(0L, writer, ctx);
        assertFalse("Writer should contain data after write", writer.getBuffer().length() == 0);
        assertEquals("0", writer.toString());
    }
}
