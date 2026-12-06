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

    /** Minimal stub implementation of WriterContext – only the methods required for compilation. */
    private static class StubWriterContext implements WriterContext {
        @Override
        public WriteOptions getWriteOptions() {
            return null; // not used by ByteArrayWriter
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
            return Collections.emptyMap(); // not used by ByteArrayWriter
        }
    }

    private final ByteArrayWriter writer = new ByteArrayWriter();
    private final WriterContext stubContext = new StubWriterContext();

    @Test
    public void writePrimitiveForm_writesBase64String_forNonEmptyArray() throws IOException {
        // Arrange – a known byte array whose Base64 representation is deterministic
        byte[] data = new byte[] { 1, 2, 3, 4 };
        StringWriter out = new StringWriter();

        // Act
        writer.writePrimitiveForm(data, out, stubContext);

        // Assert – the writer should contain a JSON string literal with the Base64 value
        // Base64.encodeToString(new byte[]{1,2,3,4}) == "AQIDBA=="
        assertEquals("\"AQIDBA==\"", out.toString());
    }

    @Test
    public void writePrimitiveForm_writesEmptyString_forEmptyArray() throws IOException {
        // Arrange
        byte[] empty = new byte[0];
        StringWriter out = new StringWriter();

        // Act
        writer.writePrimitiveForm(empty, out, stubContext);

        // Assert – an empty byte array yields an empty Base64 string, still quoted
        assertEquals("\"\"", out.toString());
    }

    @Test
    public void writePrimitiveForm_handlesLargeArray() throws IOException {
        // Arrange – 256 bytes with values 0..255
        byte[] large = new byte[256];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) i;
        }
        StringWriter out = new StringWriter();

        // Act
        writer.writePrimitiveForm(large, out, stubContext);

        // Assert – verify that the output starts and ends with quotes and contains a Base64 string
        String result = out.toString();
        assertTrue("Result should start with a quote", result.startsWith("\""));
        assertTrue("Result should end with a quote", result.endsWith("\""));
        // Strip the surrounding quotes to get the raw Base64 payload
        String base64Payload = result.substring(1, result.length() - 1);
        // The payload length for 256 bytes should be 344 characters (ceil(256/3)*4)
        assertEquals(344, base64Payload.length());
    }

    @Test
    public void hasPrimitiveForm_alwaysReturnsTrue() {
        // The method does not depend on the context; null is acceptable.
        assertTrue(writer.hasPrimitiveForm(null));
        assertTrue(writer.hasPrimitiveForm(stubContext));
    }

    @Test(expected = ClassCastException.class)
    public void writePrimitiveForm_throwsClassCastException_whenObjectIsNotByteArray() throws IOException {
        // Arrange – pass an incompatible object (e.g., a String)
        String notAByteArray = "not bytes";
        StringWriter out = new StringWriter();

        // Act – this should throw ClassCastException because the method casts directly to byte[]
        writer.writePrimitiveForm(notAByteArray, out, stubContext);
    }

    @Test(expected = NullPointerException.class)
    public void writePrimitiveForm_throwsNullPointerException_whenWriterIsNull() throws IOException {
        // Arrange – a valid byte array but a null Writer
        byte[] data = new byte[] { 10, 20 };

        // Act – this should throw NPE when the method attempts to write to a null Writer
        writer.writePrimitiveForm(data, null, stubContext);
    }
}
