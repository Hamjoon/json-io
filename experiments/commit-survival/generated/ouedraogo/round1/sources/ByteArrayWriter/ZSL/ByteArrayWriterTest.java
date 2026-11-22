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

    /** Minimal stub implementation of WriterContext – only the methods required for the test are provided. */
    private static class StubWriterContext implements WriterContext {
        @Override public WriteOptions getWriteOptions() { return null; }
        @Override public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException { /* no‑op */ }
        @Override public void writeImpl(Object obj, boolean showType) throws IOException { /* no‑op */ }
        @Override public Map<Object, Long> getObjsReferenced() { return Collections.emptyMap(); }
    }

    private final ByteArrayWriter writer = new ByteArrayWriter();
    private final WriterContext context = new StubWriterContext();

    @Test
    public void testHasPrimitiveFormAlwaysTrue() {
        assertTrue("hasPrimitiveForm should always return true", writer.hasPrimitiveForm(context));
    }

    @Test
    public void testWritePrimitiveFormSimpleArray() throws IOException {
        byte[] data = new byte[] { 1, 2, 3 };
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        Writer out = new StringWriter();

        writer.writePrimitiveForm(data, out, context);
        String result = out.toString();

        // writeBasicString surrounds the value with double quotes
        assertEquals("Result must be a quoted Base64 string",
                "\"" + expectedBase64 + "\"", result);
    }

    @Test
    public void testWritePrimitiveFormEmptyArray() throws IOException {
        byte[] data = new byte[0];
        String expectedBase64 = Base64.getEncoder().encodeToString(data); // should be empty string
        Writer out = new StringWriter();

        writer.writePrimitiveForm(data, out, context);
        String result = out.toString();

        assertEquals("Empty array should produce empty JSON string", "\"\"", result);
        assertEquals("Base64 of empty array is empty string", expectedBase64, "");
    }

    @Test
    public void testWritePrimitiveFormLargeArray() throws IOException {
        // 256 bytes with a repeating pattern
        byte[] data = new byte[256];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i & 0xFF);
        }
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        Writer out = new StringWriter();

        writer.writePrimitiveForm(data, out, context);
        String result = out.toString();

        assertEquals("Large array must be correctly Base64‑encoded and quoted",
                "\"" + expectedBase64 + "\"", result);
    }

    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveFormNullArrayThrowsNPE() throws IOException {
        writer.writePrimitiveForm(null, new StringWriter(), context);
    }
}
