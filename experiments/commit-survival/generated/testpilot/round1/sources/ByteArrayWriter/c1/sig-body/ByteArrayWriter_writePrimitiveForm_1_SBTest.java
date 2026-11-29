package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.ByteArrayWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.util.Base64;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

/**
 * Tests the {@link ByteArrayWriter#writePrimitiveForm(Object, java.io.Writer, WriterContext)} method.
 */
public class ByteArrayWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange
        byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        StringWriter output = new StringWriter();
        WriterContext context = mock(WriterContext.class);
        ByteArrayWriter writer = new ByteArrayWriter();

        // Act
        writer.writePrimitiveForm(data, output, context);

        // Assert – writeBasicString surrounds the value with double quotes.
        assertEquals('"' + expectedBase64 + '"', output.toString());
    }
}
