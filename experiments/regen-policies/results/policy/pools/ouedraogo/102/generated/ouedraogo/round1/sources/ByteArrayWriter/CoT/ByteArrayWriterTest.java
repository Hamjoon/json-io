package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Base64;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    /** Minimal stub for WriterContext – the ByteArrayWriter does not use any of its methods. */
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
            return null;
        }
    }

    private final ByteArrayWriter writer = new ByteArrayWriter();
    private final WriterContext dummyContext = new DummyWriterContext();

    /** Basic functionality: a non‑empty byte array is written as a Base64 string. */
    @Test
    public void testWritePrimitiveFormWritesBase64() throws IOException {
        byte[] data = new byte[] { 10, 20, 30, 40, 50 };
        String expected = Base64.getEncoder().encodeToString(data);

        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(data, out, dummyContext);

        assertEquals("Base64 representation should be written to the writer", expected, out.toString());
    }

    /** Edge case: empty byte array should result in an empty string. */
    @Test
    public void testWritePrimitiveFormEmptyArray() throws IOException {
        byte[] empty = new byte[0];
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(empty, out, dummyContext);

        assertEquals("Empty byte array must produce empty output", "", out.toString());
    }

    /** Edge case: passing a null object should raise a NullPointerException (cast succeeds, encoder fails). */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveFormNullInput() throws IOException {
        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(null, out, dummyContext);
    }

    /** Verify that IOException from the underlying Writer is propagated. */
    @Test(expected = IOException.class)
    public void testWritePrimitiveFormPropagatesIOException() throws IOException {
        byte[] data = new byte[] { 1, 2, 3 };
        Writer throwingWriter = new Writer() {
            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced");
            }

            @Override
            public void flush() throws IOException { /* no‑op */ }

            @Override
            public void close() throws IOException { /* no‑op */ }
        };

        writer.writePrimitiveForm(data, throwingWriter, dummyContext);
    }

    /** The hasPrimitiveForm method must always return true, even when the context is null. */
    @Test
    public void testHasPrimitiveFormAlwaysTrue() {
        assertTrue("hasPrimitiveForm should return true for a valid context", writer.hasPrimitiveForm(dummyContext));
        assertTrue("hasPrimitiveForm should return true for a null context", writer.hasPrimitiveForm(null));
    }
}
