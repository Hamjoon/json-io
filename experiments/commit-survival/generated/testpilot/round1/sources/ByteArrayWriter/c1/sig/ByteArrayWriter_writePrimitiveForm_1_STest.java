package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.ByteArrayWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;
import java.util.Base64;
import static org.junit.Assert.*;

public class ByteArrayWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange
        ByteArrayWriter writer = new ByteArrayWriter();
        byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        String expectedJson = "\"" + expectedBase64 + "\"";

        Writer output = new StringWriter();
        WriterContext context = org.mockito.Mockito.mock(WriterContext.class);

        // Act
        writer.writePrimitiveForm(data, output, context);
        String actual = output.toString();

        // Assert
        assertEquals("ByteArrayWriter should write a base64‑encoded JSON string", expectedJson, actual);
    }
}
