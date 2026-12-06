package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;
import static org.junit.Assert.*;

public class ByteArrayWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange: a simple byte array and the objects needed for the call
        byte[] data = new byte[] { 1, 2, 3, 4 };
        ByteArrayWriter writer = new ByteArrayWriter();
        Writer output = new StringWriter();
        WriterContext context = org.mockito.Mockito.mock(WriterContext.class);

        // Act: write the primitive form of the byte array
        writer.writePrimitiveForm(data, output, context);

        // Assert: the writer should emit a JSON string containing the Base64 representation of the byte array
        String result = output.toString();
        assertEquals("\"AQIDBA==\"", result);
    }
}
