package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Base64;

import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    // Helper method to create a minimal WriterContext (not used by ByteArrayWriter)
    private static WriterContext dummyContext() {
        return new WriterContext() {
            @Override public com.cedarsoftware.io.WriteOptions getWriteOptions() { return null; }
            @Override public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {}
            @Override public void writeImpl(Object obj, boolean showType) throws IOException {}
            @Override public java.util.Map<Object, Long> getObjsReferenced() { return java.util.Collections.emptyMap(); }
        };
    }

    /**
     * Verify that {@code hasPrimitiveForm} always returns {@code true}
     * regardless of the supplied context.
     */
    @Test
    public void testHasPrimitiveFormAlwaysTrue() {
        ByteArrayWriter writer = new ByteArrayWriter();
        assertTrue("hasPrimitiveForm should return true", writer.hasPrimitiveForm(dummyContext()));
    }

    /**
     * Write a non‑empty byte array and verify that the output contains the
     * correct Base64 representation wrapped in JSON quotes (as performed by
     * JsonWriter.writeBasicString).
     */
    @Test
    public void testWritePrimitiveFormTypicalArray() throws IOException {
        byte[] data = new byte[] { (byte)0x01, (byte)0x02, (byte)0xFF };
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        String expectedJsonString = "\"" + expectedBase64 + "\"";

        Writer out = new StringWriter();
        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(data, out, dummyContext());

        assertEquals("Output should be the Base64 string wrapped in quotes",
                     expectedJsonString, out.toString());
    }

    /**
     * An empty byte array should be encoded to an empty Base64 string
     * (i.e. an empty JSON string: "").
     */
    @Test
    public void testWritePrimitiveFormEmptyArray() throws IOException {
        byte[] data = new byte[0];
        String expectedJsonString = "\"\"";

        Writer out = new StringWriter();
        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(data, out, dummyContext());

        assertEquals("Empty byte array should produce empty JSON string", expectedJsonString, out.toString());
    }

    /**
     * Passing {@code null} as the object should result in a {@link NullPointerException}
     * because the implementation casts the argument to {@code byte[]} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveFormNullArgument() throws IOException {
        Writer out = new StringWriter();
        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(null, out, dummyContext());
    }

    /**
     * Passing an object that is not a {@code byte[]} should cause a {@link ClassCastException}
     * due to the unchecked cast inside the method.
     */
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveFormWrongType() throws IOException {
        Writer out = new StringWriter();
        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(new int[]{1, 2, 3}, out, dummyContext());
    }

    /**
     * Verify that the method works correctly with a large byte array (e.g., 10 KB)
     * to ensure no hidden size limits exist.
     */
    @Test
    public void testWritePrimitiveFormLargeArray() throws IOException {
        int size = 10 * 1024; // 10 KB
        byte[] data = new byte[size];
        for (int i = 0; i < size; i++) {
            data[i] = (byte) (i % 256);
        }

        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        String expectedJsonString = "\"" + expectedBase64 + "\"";

        Writer out = new StringWriter();
        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(data, out, dummyContext());

        assertEquals("Large array should be correctly Base64‑encoded", expectedJsonString, out.toString());
    }
}
