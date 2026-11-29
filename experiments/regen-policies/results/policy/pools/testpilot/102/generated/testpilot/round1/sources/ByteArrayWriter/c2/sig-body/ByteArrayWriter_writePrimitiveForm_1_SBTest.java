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
        // Arrange: a known byte array and its Base64 representation
        byte[] data = new byte[] {1, 2, 3, 4};
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        String expectedJsonString = "\"" + expectedBase64 + "\"";

        Writer output = new StringWriter();
        WriterContext context = null; // context is not used by the method under test

        ByteArrayWriter writer = new ByteArrayWriter();

        // Act: invoke the method under test
        writer.writePrimitiveForm(data, output, context);

        // Assert: the writer should have produced a quoted Base64 string
        assertEquals(expectedJsonString, output.toString());
    }
}
