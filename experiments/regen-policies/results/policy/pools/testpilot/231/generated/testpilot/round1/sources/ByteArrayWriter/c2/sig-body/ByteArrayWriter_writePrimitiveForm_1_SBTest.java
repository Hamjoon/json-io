package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.ByteArrayWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Base64;

import static org.junit.Assert.*;

public class ByteArrayWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange: create a sample byte array and the expected Base64 representation
        byte[] sampleBytes = new byte[] { 1, 2, 3, 4, 5 };
        String expectedBase64 = Base64.getEncoder().encodeToString(sampleBytes);
        String expectedJsonString = "\"" + expectedBase64 + "\"";

        // Use a StringWriter to capture the output
        StringWriter output = new StringWriter();

        // WriterContext can be a simple mock; its behavior is not used in this method
        WriterContext mockContext = org.mockito.Mockito.mock(WriterContext.class);

        // Act: invoke the method under test
        ByteArrayWriter writer = new ByteArrayWriter();
        writer.writePrimitiveForm(sampleBytes, output, mockContext);

        // Assert: the output should be the JSON string containing the Base64 value
        assertEquals("The writer should output the Base64 string wrapped in quotes",
                expectedJsonString, output.toString());
    }
}
