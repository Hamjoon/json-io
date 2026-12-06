package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Base64;
import static org.junit.Assert.*;

public class ByteArrayWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange
        byte[] data = new byte[] { (byte)0x01, (byte)0x02, (byte)0x03, (byte)0x04 };
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        String expectedJsonString = "\"" + expectedBase64 + "\"";

        Writer output = new StringWriter();
        WriterContext context = org.mockito.Mockito.mock(WriterContext.class);
        ByteArrayWriter writer = new ByteArrayWriter();

        // Act
        writer.writePrimitiveForm(data, output, context);

        // Assert
        assertEquals("The JSON writer should output the Base64 representation wrapped in quotes",
                     expectedJsonString, output.toString());
    }
}
