package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Base64;

import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    private final ByteArrayWriter writer = new ByteArrayWriter();

    /**
     * Helper that invokes writePrimitiveForm and returns the raw string written to the writer.
     */
    private String writeBytes(byte[] data) throws IOException {
        StringWriter out = new StringWriter();
        // The context is not used by ByteArrayWriter, so we can safely pass null.
        writer.writePrimitiveForm(data, out, null);
        return out.toString();
    }

    @Test
    public void testWritePrimitiveForm_EmptyArray() throws IOException {
        byte[] empty = new byte[0];
        String result = writeBytes(empty);
        // Base64 of empty array is an empty string, wrapped in JSON quotes.
        assertEquals("\"\"", result);
    }

    @Test
    public void testWritePrimitiveForm_SimpleArray() throws IOException {
        byte[] data = "hello".getBytes("UTF-8");
        String result = writeBytes(data);
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        assertEquals("\"" + expectedBase64 + "\"", result);
    }

    @Test
    public void testWritePrimitiveForm_AllByteValues() throws IOException {
        byte[] allBytes = new byte[256];
        for (int i = 0; i < 256; i++) {
            allBytes[i] = (byte) i;
        }
        String result = writeBytes(allBytes);
        String expectedBase64 = Base64.getEncoder().encodeToString(allBytes);
        assertEquals("\"" + expectedBase64 + "\"", result);
    }

    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_NonByteArrayThrows() throws IOException {
        // Passing an object that is not a byte[] should result in a ClassCastException.
        StringWriter out = new StringWriter();
        writer.writePrimitiveForm("not a byte array", out, null);
    }

    @Test
    public void testHasPrimitiveForm_AlwaysTrue() {
        // The context is irrelevant; even a null reference should not affect the result.
        assertTrue(writer.hasPrimitiveForm(null));
    }

    @Test
    public void testHasPrimitiveForm_WithDummyContext() {
        // Provide a minimal WriterContext implementation to ensure the method works with a real object.
        WriterContext dummyContext = new WriterContext() {
            @Override public WriteOptions getWriteOptions() { return null; }
            @Override public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {}
            @Override public void writeImpl(Object obj, boolean showType) throws IOException {}
            @Override public java.util.Map<Object, Long> getObjsReferenced() { return null; }
        };
        assertTrue(writer.hasPrimitiveForm(dummyContext));
    }
}
