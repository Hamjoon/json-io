package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    /**
     * Simple stub implementation of {@link WriterContext} that satisfies the interface
     * without pulling in any library‑specific behaviour.  All methods are no‑ops
     * except {@link #getWriteOptions()} which returns {@code null} because the
     * {@code ByteArrayWriter} does not query the options.
     */
    private static class StubWriterContext implements WriterContext {
        @Override
        public WriteOptions getWriteOptions() {
            return null; // not used by ByteArrayWriter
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
            return Collections.emptyMap(); // not used
        }
    }

    private final ByteArrayWriter writer = new ByteArrayWriter();
    private final WriterContext context = new StubWriterContext();

    /** 
     * Verify that a normal byte array is correctly Base64‑encoded and written as a JSON string.
     */
    @Test
    public void testWritePrimitiveForm_NormalArray() throws IOException {
        byte[] data = new byte[] {1, 2, 3}; // Base64 => "AQID"
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(data, out, context);

        // JsonWriter.writeBasicString surrounds the value with double quotes.
        assertEquals("\"AQID\"", out.toString());
    }

    /**
     * Verify that an empty byte array results in an empty JSON string ("").
     */
    @Test
    public void testWritePrimitiveForm_EmptyArray() throws IOException {
        byte[] empty = new byte[0];
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(empty, out, context);

        assertEquals("\"\"", out.toString());
    }

    /**
     * Verify that {@code hasPrimitiveForm} always returns {@code true}
     * irrespective of the supplied {@link WriterContext}.
     */
    @Test
    public void testHasPrimitiveForm_AlwaysTrue() {
        assertTrue(writer.hasPrimitiveForm(context));
    }

    /**
     * Passing {@code null} as the object to be written should result in a
     * {@link NullPointerException} because {@code Base64#getEncoder()
     * .encodeToString(null)} throws NPE.
     */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullObject() throws IOException {
        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(null, out, context);
    }

    /**
     * Passing an object that is not a {@code byte[]} should cause a
     * {@link ClassCastException} when the method attempts to cast.
     */
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_WrongType() throws IOException {
        StringWriter out = new StringWriter();
        writer.writePrimitiveForm("not a byte array", out, context);
    }

    /**
     * Edge case: a relatively large byte array (e.g., 10 KB) should still be
     * encoded correctly without throwing an exception.
     */
    @Test
    public void testWritePrimitiveForm_LargeArray() throws IOException {
        byte[] large = new byte[10 * 1024]; // 10 KB of zeros
        // Fill with a pattern to avoid all‑zero optimisation surprises
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i % 256);
        }

        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(large, out, context);

        // The encoded string should be non‑empty and start with the Base64
        // representation of the first few bytes (0,1,2 => "AAEC").
        assertTrue(out.toString().startsWith("\"AAEC"));
    }
}
