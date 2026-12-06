package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.writers.ByteArrayWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;
import java.util.Base64;
import org.mockito.Mockito;

public class ByteArrayWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange
        ByteArrayWriter writer = new ByteArrayWriter();
        byte[] data = new byte[] {1, 2, 3, 4};
        StringWriter out = new StringWriter();
        WriterContext ctx = Mockito.mock(WriterContext.class);

        // Act
        writer.writePrimitiveForm(data, out, ctx);

        // Assert
        String expected = "\"" + Base64.getEncoder().encodeToString(data) + "\"";
        assertEquals("ByteArrayWriter should write the base64 representation of the byte array surrounded by quotes",
                     expected, out.toString());
    }
}
