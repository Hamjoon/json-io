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

    /** Minimal stub of WriterContext – only the methods required for the tests are implemented. */
    private static class StubWriterContext implements WriterContext {
        @Override public WriteOptions getWriteOptions() { return null; }
        @Override public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException { /*no‑op*/ }
        @Override public void writeImpl(Object obj, boolean showType) throws IOException { /*no‑op*/ }
        @Override public Map<Object, Long> getObjsReferenced() { return Collections.emptyMap(); }
    }

    private final ByteArrayWriter writer = new ByteArrayWriter();
    private final WriterContext context = new StubWriterContext();

    @Test
    public void testWritePrimitiveForm_TypicalArray() throws IOException {
        byte[] data = new byte[] { (byte)0x01, (byte)0x02, (byte)0xFF, (byte)0x00 };
        String expectedBase64 = java.util.Base64.getEncoder().encodeToString(data);

        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(data, out, context);
        String result = out.toString();

        // The JsonWriter.writeBasicString method writes a JSON string literal, i.e. it surrounds the
        // value with double quotes.  Verify both the quotes and the exact Base64 payload.
        assertTrue("Result should start with a double quote", result.startsWith("\""));
        assertTrue("Result should end with a double quote", result.endsWith("\""));
        // Strip the surrounding quotes to compare the raw Base64 payload.
        String payload = result.substring(1, result.length() - 1);
        assertEquals("Base64 payload does not match expected encoding", expectedBase64, payload);
    }

    @Test
    public void testWritePrimitiveForm_EmptyArray() throws IOException {
        byte[] data = new byte[0];
        String expectedBase64 = java.util.Base64.getEncoder().encodeToString(data); // should be ""

        StringWriter out = new StringWriter();
        writer.writePrimitiveForm(data, out, context);
        String result = out.toString();

        // Expect an empty JSON string literal: "" (two quotes with nothing between)
        assertEquals("Empty byte array should produce an empty JSON string literal", "\"\"", result);
        // Verify that the stripped payload equals the expected Base64 (which is an empty string)
        String payload = result.substring(1, result.length() - 1);
        assertEquals("Payload for empty array should be empty", expectedBase64, payload);
    }

    @Test
    public void testWritePrimitiveForm_NullArgumentThrowsNPE() {
        StringWriter out = new StringWriter();
        try {
            writer.writePrimitiveForm(null, out, context);
            fail("Expected NullPointerException when passing null byte array");
        } catch (NullPointerException e) {
            // Expected – Base64 encoder will NPE on a null argument.
        } catch (IOException e) {
            fail("Unexpected IOException: " + e.getMessage());
        }
    }

    @Test
    public void testHasPrimitiveForm_AlwaysTrue() {
        assertTrue("hasPrimitiveForm should always return true", writer.hasPrimitiveForm(context));
    }
}
