package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    /**
     * Minimal concrete implementation of {@link WriterContext} that satisfies the
     * contract required by {@link ByteArrayWriter}.  The methods are no‑ops because
     * {@code ByteArrayWriter} does not use any of them – it only needs a non‑null
     * instance to be passed.
     */
    private static class SimpleWriterContext implements WriterContext {
        private final WriteOptions options = new WriteOptions();

        @Override
        public WriteOptions getWriteOptions() {
            return options;
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // no‑op for this test
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // no‑op for this test
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            return Collections.emptyMap();
        }
    }

    private final ByteArrayWriter writer = new ByteArrayWriter();
    private final WriterContext context = new SimpleWriterContext();

    /**
     * Verify that a typical non‑empty byte array is written as a JSON string
     * containing the Base64 representation of the array.
     */
    @Test
    public void testWritePrimitiveForm_NonEmptyArray() throws IOException {
        byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(data, out, context);

        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        // writeBasicString writes a JSON string, i.e. quoted and escaped.
        String expectedJson = "\"" + expectedBase64 + "\"";

        assertEquals("The writer should output a quoted Base64 string", expectedJson, out.toString());
    }

    /**
     * An empty byte array must result in an empty JSON string ("").
     */
    @Test
    public void testWritePrimitiveForm_EmptyArray() throws IOException {
        byte[] empty = new byte[0];
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(empty, out, context);

        assertEquals("\"\"", out.toString());
    }

    /**
     * Passing {@code null} as the object should cause a {@link NullPointerException}
     * because the implementation casts directly to {@code byte[]}.
     */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullArgument() throws IOException {
        writer.writePrimitiveForm(null, new StringWriter(), context);
    }

    /**
     * {@code hasPrimitiveForm} is defined to always return {@code true} regardless of
     * the supplied {@link WriterContext}.  This test confirms that behaviour.
     */
    @Test
    public void testHasPrimitiveForm_AlwaysTrue() {
        assertTrue("hasPrimitiveForm must always return true", writer.hasPrimitiveForm(context));

        // also verify with a different (still valid) context instance
        WriterContext anotherContext = new SimpleWriterContext();
        assertTrue("hasPrimitiveForm must be true for any context", writer.hasPrimitiveForm(anotherContext));
    }
}
