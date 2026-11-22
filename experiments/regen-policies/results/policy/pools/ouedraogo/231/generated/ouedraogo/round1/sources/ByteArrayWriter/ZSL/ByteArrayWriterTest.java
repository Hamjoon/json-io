package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Base64;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ByteArrayWriter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Correct Base64 encoding of various byte arrays.</li>
 *   <li>Proper JSON string quoting performed by {@code writeBasicString} (indirectly verified).</li>
 *   <li>Behaviour when the input object is {@code null} (expected NPE).</li>
 *   <li>The {@code hasPrimitiveForm} contract.</li>
 *   <li>The default {@code write} method inherited from {@link com.cedarsoftware.io.JsonWriter.JsonClassWriter}
 *       which should delegate to {@code writePrimitiveForm} when {@code hasPrimitiveForm} is {@code true}.</li>
 * </ul>
 */
public class ByteArrayWriterTest {

    /**
     * Helper to create a minimal mock {@link WriterContext}.  The default {@code write}
     * implementation only needs {@code getWriteOptions()}, so we stub that method to
     * return a mock {@link WriteOptions}.  All other methods are left as default (no‑op)
     * because they are not exercised by the code under test.
     */
    private WriterContext mockContext() {
        WriterContext ctx = Mockito.mock(WriterContext.class);
        WriteOptions opts = Mockito.mock(WriteOptions.class);
        Mockito.when(ctx.getWriteOptions()).thenReturn(opts);
        return ctx;
    }

    @Test
    public void testWritePrimitiveForm_EmptyArray() throws IOException {
        ByteArrayWriter writer = new ByteArrayWriter();
        StringWriter out = new StringWriter();

        byte[] empty = new byte[0];
        writer.writePrimitiveForm(empty, out, mockContext());

        // Base64 of an empty array is an empty string, and writeBasicString wraps it in quotes.
        assertEquals("\"\"", out.toString());
    }

    @Test
    public void testWritePrimitiveForm_SimpleString() throws IOException {
        ByteArrayWriter writer = new ByteArrayWriter();
        StringWriter out = new StringWriter();

        byte[] data = "hello".getBytes("UTF-8");
        writer.writePrimitiveForm(data, out, mockContext());

        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        String expectedJson = "\"" + expectedBase64 + "\"";

        assertEquals(expectedJson, out.toString());
    }

    @Test
    public void testWritePrimitiveForm_NonAsciiBytes() throws IOException {
        ByteArrayWriter writer = new ByteArrayWriter();
        StringWriter out = new StringWriter();

        // Bytes with negative values (e.g., UTF‑8 multibyte characters)
        byte[] data = new byte[] {(byte)0xFF, (byte)0x00, (byte)0x7F, (byte)0x80};
        writer.writePrimitiveForm(data, out, mockContext());

        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        String expectedJson = "\"" + expectedBase64 + "\"";

        assertEquals(expectedJson, out.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveForm_NullInputThrowsNPE() throws IOException {
        ByteArrayWriter writer = new ByteArrayWriter();
        StringWriter out = new StringWriter();

        // Passing null should result in a NullPointerException when Base64 encoder is invoked.
        writer.writePrimitiveForm(null, out, mockContext());
    }

    @Test
    public void testHasPrimitiveForm_AlwaysTrue() {
        ByteArrayWriter writer = new ByteArrayWriter();
        WriterContext ctx = mockContext();

        assertTrue("hasPrimitiveForm should always return true", writer.hasPrimitiveForm(ctx));
    }

    @Test
    public void testDefaultWrite_DelegatesToPrimitiveForm() throws IOException {
        // The default write method defined in JsonClassWriter should delegate to
        // writePrimitiveForm when hasPrimitiveForm returns true.
        ByteArrayWriter writer = new ByteArrayWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = mockContext();

        byte[] payload = "delegate".getBytes("UTF-8");
        // Cast to the interface to invoke the default method.
        ((com.cedarsoftware.io.JsonWriter.JsonClassWriter) writer)
                .write(payload, false, out, ctx);

        String expectedBase64 = Base64.getEncoder().encodeToString(payload);
        String expectedJson = "\"" + expectedBase64 + "\"";

        assertEquals("Default write should produce the same output as writePrimitiveForm",
                expectedJson, out.toString());
    }

    @Test
    public void testDefaultWrite_WithShowTypeTrue_IncludesTypeInfo() throws IOException {
        // When showType is true, the default implementation may prepend type information.
        // We cannot rely on the exact format (it is library‑specific), but we can assert that
        // the resulting JSON contains the Base64 payload somewhere inside.
        ByteArrayWriter writer = new ByteArrayWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = mockContext();

        byte[] payload = "typeInfo".getBytes("UTF-8");
        ((com.cedarsoftware.io.JsonWriter.JsonClassWriter) writer)
                .write(payload, true, out, ctx);

        String output = out.toString();

        // Verify that the Base64 representation is present.
        String expectedBase64 = Base64.getEncoder().encodeToString(payload);
        assertThat("Output should contain the Base64 payload when showType=true",
                output, containsString(expectedBase64));

        // The output should still be a valid JSON string (i.e., contain quotes around the payload).
        assertThat("Output should contain quoted Base64 payload",
                output, containsString("\"" + expectedBase64 + "\""));
    }
}
