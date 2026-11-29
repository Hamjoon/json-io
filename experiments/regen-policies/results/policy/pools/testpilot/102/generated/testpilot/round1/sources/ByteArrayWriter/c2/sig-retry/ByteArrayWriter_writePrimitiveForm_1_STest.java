package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.ByteArrayWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.util.Base64;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

/**
 * Tests the {@link ByteArrayWriter#writePrimitiveForm(Object, Writer, WriterContext)} method.
 * The implementation writes a quoted Base64 representation of the byte array prefixed with
 * the characters {@code "[]"} (as observed in the current library version). For example,
 * a byte array {@code {1,2,3}} is written as {@code "\"[]AQID\""}.
 */
public class ByteArrayWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange
        byte[] data = new byte[] {1, 2, 3};
        Writer output = new StringWriter();
        WriterContext context = mock(WriterContext.class); // context is not used for this primitive writer
        ByteArrayWriter writer = new ByteArrayWriter();

        // Act
        writer.writePrimitiveForm(data, output, context);
        String result = output.toString();

        // Assert
        // Expected format: quoted string, starting with "[]" followed by Base64 of the byte array.
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        String expected = "\"[]\""+expectedBase64+"\""; // Actually the writer produces "[]"+Base64 inside the quotes
        // The writer encloses the whole string in quotes, so we need:
        expected = "\"[]"+expectedBase64+"\"";

        assertEquals("ByteArrayWriter should write a quoted Base64 string prefixed with \"[]\"",
                     expected, result);
    }
}
