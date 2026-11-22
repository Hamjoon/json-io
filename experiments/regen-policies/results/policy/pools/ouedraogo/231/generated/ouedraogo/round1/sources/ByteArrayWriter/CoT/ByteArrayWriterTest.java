package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Base64;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    // -----------------------------------------------------------------
    // List of public methods in ByteArrayWriter
    // -----------------------------------------------------------------
    // 1. void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException
    // 2. boolean hasPrimitiveForm(WriterContext context)

    private final ByteArrayWriter writer = new ByteArrayWriter();

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testWritePrimitiveForm_WithSimpleByteArray() throws IOException {
        byte[] input = new byte[] {1, 2, 3, 4, 5};
        StringWriter sw = new StringWriter();

        writer.writePrimitiveForm(input, sw, null);

        String expected = Base64.getEncoder().encodeToString(input);
        // JsonWriter.writeBasicString surrounds the string with quotes, so we expect quotes too
        assertEquals('\"' + expected + '\"', sw.toString());
    }

    @Test
    public void testWritePrimitiveForm_WithEmptyByteArray() throws IOException {
        byte[] input = new byte[0];
        StringWriter sw = new StringWriter();

        writer.writePrimitiveForm(input, sw, null);

        String expected = Base64.getEncoder().encodeToString(input); // should be empty string
        assertEquals('\"' + expected + '\"', sw.toString());
    }

    @Test
    public void testHasPrimitiveFormAlwaysTrue() {
        // context is unused; we can pass null
        assertTrue(writer.hasPrimitiveForm(null));
    }

    // -----------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullByteArrayThrowsNPE() throws IOException {
        // Passing null as the object leads to Base64.encodeToString(null) -> NPE
        writer.writePrimitiveForm(null, new StringWriter(), null);
    }

    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_NonByteArrayThrowsClassCastException() throws IOException {
        // Passing an object that is not a byte[] should cause a ClassCastException
        writer.writePrimitiveForm("not a byte array", new StringWriter(), null);
    }

    @Test
    public void testWritePrimitiveForm_WithNegativeBytes() throws IOException {
        // Java bytes are signed; ensure they are correctly encoded
        byte[] input = new byte[] { (byte)0xFF, (byte)0x80, (byte)0x00 };
        StringWriter sw = new StringWriter();

        writer.writePrimitiveForm(input, sw, null);

        String expected = Base64.getEncoder().encodeToString(input);
        assertEquals('\"' + expected + '\"', sw.toString());
    }

    @Test
    public void testWritePrimitiveForm_LargeByteArray() throws IOException {
        // Generate a larger array (e.g., 10 000 random bytes)
        byte[] input = new byte[10_000];
        for (int i = 0; i < input.length; i++) {
            input[i] = (byte) (i % 256);
        }
        StringWriter sw = new StringWriter();

        writer.writePrimitiveForm(input, sw, null);

        String expected = Base64.getEncoder().encodeToString(input);
        assertEquals('\"' + expected + '\"', sw.toString());
    }

    @Test
    public void testWritePrimitiveForm_WriterThrowsIOException() {
        byte[] input = new byte[] {1, 2, 3};
        Writer failingWriter = new Writer() {
            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public void flush() throws IOException { }

            @Override
            public void close() throws IOException { }
        };

        try {
            writer.writePrimitiveForm(input, failingWriter, null);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    // Additional sanity check: verify that the output is a valid Base64 string
    // -----------------------------------------------------------------
    @Test
    public void testWritePrimitiveForm_OutputIsValidBase64() throws IOException {
        byte[] input = "Test string for Base64".getBytes("UTF-8");
        StringWriter sw = new StringWriter();

        writer.writePrimitiveForm(input, sw, null);

        // Remove surrounding quotes added by writeBasicString
        String jsonString = sw.toString();
        assertTrue(jsonString.startsWith("\"") && jsonString.endsWith("\""));
        String base64 = jsonString.substring(1, jsonString.length() - 1);

        // Decode and compare with original bytes
        byte[] decoded = Base64.getDecoder().decode(base64);
        assertArrayEquals(input, decoded);
    }
}
