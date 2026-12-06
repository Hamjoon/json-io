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

    /** Minimal stub implementation of WriterContext used by the tests. */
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

    /** Writer that always throws an IOException when any write method is invoked. */
    private static class ExceptionThrowingWriter extends Writer {
        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced IOException for testing");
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

    /** 1. List of public methods in ByteArrayWriter */
    /*
        public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException
        public boolean hasPrimitiveForm(WriterContext context)
    */

    /** 2. Basic functionality test for writePrimitiveForm */
    @Test
    public void testWritePrimitiveForm_Basic() throws IOException {
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5};
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        StringWriter sw = new StringWriter();

        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(data, sw, new StubWriterContext());

        // writeBasicString surrounds the string with double quotes
        assertEquals('"' + expectedBase64 + '"', sw.toString());
    }

    /** 3. Basic functionality test for hasPrimitiveForm */
    @Test
    public void testHasPrimitiveForm_ReturnsTrue() {
        ByteArrayWriter writer = new ByteArrayWriter();
        assertTrue(writer.hasPrimitiveForm(new StubWriterContext()));
    }

    /** 4. Edge case: empty byte array */
    @Test
    public void testWritePrimitiveForm_EmptyArray() throws IOException {
        byte[] empty = new byte[0];
        StringWriter sw = new StringWriter();

        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(empty, sw, new StubWriterContext());

        // Base64 of an empty array is an empty string, still quoted
        assertEquals("\"\"", sw.toString());
    }

    /** 5. Edge case: null object passed – should throw NullPointerException */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullObject() throws IOException {
        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(null, new StringWriter(), new StubWriterContext());
    }

    /** 6. Edge case: object of wrong type – should throw ClassCastException */
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_WrongType() throws IOException {
        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(new int[]{1, 2, 3}, new StringWriter(), new StubWriterContext());
    }

    /** 7. Edge case: Writer that throws IOException */
    @Test(expected = IOException.class)
    public void testWritePrimitiveForm_WriterThrowsIOException() throws IOException {
        byte[] data = new byte[] {10, 20, 30};
        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(data, new ExceptionThrowingWriter(), new StubWriterContext());
    }

    /** 8. Edge case: passing a null WriterContext – method does not use the context, so it should succeed */
    @Test
    public void testWritePrimitiveForm_NullContext() throws IOException {
        byte[] data = new byte[] {42};
        StringWriter sw = new StringWriter();

        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(data, sw, null);

        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        assertEquals('"' + expectedBase64 + '"', sw.toString());
    }
}
