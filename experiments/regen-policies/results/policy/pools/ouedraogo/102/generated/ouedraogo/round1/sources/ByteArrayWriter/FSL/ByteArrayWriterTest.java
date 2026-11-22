package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    /**
     * Minimal concrete implementation of {@link WriterContext} that satisfies the contract
     * required by {@link ByteArrayWriter}. The implementation does not perform any real
     * writing – it only provides non‑null return values for the methods that the writer
     * might invoke.
     */
    private static class SimpleWriterContext implements WriterContext {
        @Override
        public WriteOptions getWriteOptions() {
            // Not used by ByteArrayWriter – returning null is safe.
            return null;
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // No‑op for the purpose of these tests.
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // No‑op for the purpose of these tests.
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            // An empty map is sufficient for the tests.
            return Collections.emptyMap();
        }
    }

    private final ByteArrayWriter writer = new ByteArrayWriter();
    private final WriterContext context = new SimpleWriterContext();

    @Test
    public void testHasPrimitiveFormAlwaysTrue() {
        assertTrue("hasPrimitiveForm should always return true", writer.hasPrimitiveForm(context));
    }

    @Test
    public void testWritePrimitiveFormEncodesSimpleByteArray() throws IOException {
        byte[] data = new byte[] {0, 1, 2, 3};
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(data, out, context);
        // Base64 of {0,1,2,3} is "AAECAw=="
        assertEquals("\"AAECAw==\"", out.toString());
    }

    @Test
    public void testWritePrimitiveFormEncodesEmptyArray() throws IOException {
        byte[] empty = new byte[0];
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(empty, out, context);
        // Base64 of an empty array is an empty string
        assertEquals("\"\"", out.toString());
    }

    @Test
    public void testWritePrimitiveFormEncodesArbitraryData() throws IOException {
        // Example with non‑ASCII bytes (including negative values)
        byte[] data = new byte[] {(byte)0xFF, (byte)0x80, (byte)0x7F, (byte)0x00};
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(data, out, context);
        // Compute expected Base64 using the same algorithm (Java's Base64 encoder)
        // Expected value: "/4B/AA=="
        assertEquals("\"/4B/AA==\"", out.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveFormNullInputThrowsNPE() throws IOException {
        // The implementation casts the argument to byte[] without a null check,
        // so a NullPointerException is the expected behaviour.
        writer.writePrimitiveForm(null, new StringWriter(), context);
    }

    @Test
    public void testWritePrimitiveFormDoesNotAlterWriterStateBeyondString() throws IOException {
        // Ensure that the writer only writes the Base64 string and nothing else.
        byte[] data = "test".getBytes("UTF-8");
        StringWriter out = new StringWriter();

        // Write something before calling the method to detect any extra output.
        out.append("PRE");
        writer.writePrimitiveForm(data, out, context);
        out.append("POST");

        // "test" -> Base64 "dGVzdA=="
        assertEquals("PRE\"dGVzdA==\"POST", out.toString());
    }
}
