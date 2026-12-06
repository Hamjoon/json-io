package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    /** Minimal stub implementation of {@link WriterContext} required for the tests.
     *  The {@code ByteArrayWriter} does not use any of the methods, so a no‑op
     *  implementation is sufficient. */
    private static class StubWriterContext implements WriterContext {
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
            return Collections.emptyMap();
        }
    }

    /** Writer that deliberately throws an {@link IOException} on any write
     *  operation. Used to verify that {@code ByteArrayWriter.writePrimitiveForm}
     *  propagates the exception. */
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

    private final ByteArrayWriter writer = new ByteArrayWriter();
    private final WriterContext context = new StubWriterContext();

    @Test
    public void testHasPrimitiveFormAlwaysTrue() {
        assertTrue("hasPrimitiveForm should always return true", writer.hasPrimitiveForm(context));
        // also verify that a null context does not change the result
        assertTrue("hasPrimitiveForm should return true even with null context", writer.hasPrimitiveForm(null));
    }

    @Test
    public void testWritePrimitiveForm_EmptyArray() throws IOException {
        byte[] empty = new byte[0];
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(empty, out, context);
        // Base64 of empty byte[] is an empty string, writeBasicString should quote it
        assertEquals("\"\"", out.toString());
    }

    @Test
    public void testWritePrimitiveForm_SimpleString() throws IOException {
        byte[] hello = "hello".getBytes(StandardCharsets.UTF_8);
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(hello, out, context);
        String expectedBase64 = Base64.getEncoder().encodeToString(hello);
        assertEquals('"' + expectedBase64 + '"', out.toString());
    }

    @Test
    public void testWritePrimitiveForm_AllByteValues() throws IOException {
        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            all[i] = (byte) i;
        }
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(all, out, context);
        String expectedBase64 = Base64.getEncoder().encodeToString(all);
        assertEquals('"' + expectedBase64 + '"', out.toString());

        // sanity check: the Base64 length for 256 bytes should be 344 characters (including padding)
        assertEquals(344, expectedBase64.length());
    }

    @Test
    public void testWritePrimitiveForm_NullByteArray_ThrowsNPE() {
        StringWriter out = new StringWriter();
        try {
            writer.writePrimitiveForm(null, out, context);
            fail("Expected NullPointerException when passing null as the byte array");
        } catch (NullPointerException | IOException e) {
            // Expected path – NPE is thrown before any IO occurs
            assertTrue(e instanceof NullPointerException);
        }
    }

    @Test
    public void testWritePrimitiveForm_IOExceptionPropagation() {
        byte[] data = {1, 2, 3};
        Writer failingWriter = new FailingWriter();

        try {
            writer.writePrimitiveForm(data, failingWriter, context);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }

    @Test
    public void testWritePrimitiveForm_ReusableWriter() throws IOException {
        // Verify that the writer can be called multiple times with the same StringWriter
        byte[] first = "first".getBytes(StandardCharsets.UTF_8);
        byte[] second = "second".getBytes(StandardCharsets.UTF_8);
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(first, out, context);
        writer.writePrimitiveForm(second, out, context);

        String expectedFirst = '"' + Base64.getEncoder().encodeToString(first) + '"';
        String expectedSecond = '"' + Base64.getEncoder().encodeToString(second) + '"';
        assertEquals(expectedFirst + expectedSecond, out.toString());
    }
}
