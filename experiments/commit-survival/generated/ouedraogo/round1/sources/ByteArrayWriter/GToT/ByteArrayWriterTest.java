package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    /** Simple concrete implementation of WriterContext used only for testing. */
    private static class SimpleWriterContext implements WriterContext {
        @Override
        public WriteOptions getWriteOptions() {
            return null;
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // No‑op for these tests
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // No‑op for these tests
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            return Collections.emptyMap();
        }
    }

    /** Writer that always throws an IOException – used to verify exception propagation. */
    private static class ThrowingWriter extends Writer {
        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced failure");
        }
    }

    private final ByteArrayWriter byteArrayWriter = new ByteArrayWriter();
    private final WriterContext context = new SimpleWriterContext();

    /*** 1. Basic functionality – non‑empty byte array ***/
    @Test
    public void testWritePrimitiveForm_Basic() throws IOException {
        byte[] data = "Hello, world!".getBytes("UTF-8");
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        StringWriter out = new StringWriter();

        byteArrayWriter.writePrimitiveForm(data, out, context);

        // writeBasicString writes a JSON string literal (quotes around the value)
        assertEquals('\"' + expectedBase64 + '\"', out.toString());
    }

    /*** 2. Edge case – empty byte array ***/
    @Test
    public void testWritePrimitiveForm_EmptyArray() throws IOException {
        byte[] empty = new byte[0];
        StringWriter out = new StringWriter();

        byteArrayWriter.writePrimitiveForm(empty, out, context);

        // Base64 of an empty array is an empty string, still quoted
        assertEquals("\"\"", out.toString());
    }

    /*** 3. Edge case – null input should result in NullPointerException ***/
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullInput() throws IOException {
        byteArrayWriter.writePrimitiveForm(null, new StringWriter(), context);
    }

    /*** 4. Exception propagation – underlying Writer throws IOException ***/
    @Test(expected = IOException.class)
    public void testWritePrimitiveForm_WriterThrows() throws IOException {
        byte[] data = {1, 2, 3};
        Writer throwingWriter = new ThrowingWriter();
        byteArrayWriter.writePrimitiveForm(data, throwingWriter, context);
    }

    /*** 5. hasPrimitiveForm should always return true, regardless of context ***/
    @Test
    public void testHasPrimitiveForm_AlwaysTrue_WithRealContext() {
        assertTrue(byteArrayWriter.hasPrimitiveForm(context));
    }

    @Test
    public void testHasPrimitiveForm_AlwaysTrue_WithNullContext() {
        assertTrue(byteArrayWriter.hasPrimitiveForm(null));
    }
}
