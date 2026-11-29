package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.ByteArrayWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;
import java.util.Base64;

import static org.junit.Assert.assertEquals;

public class ByteArrayWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange: sample byte array and its expected Base64 representation
        byte[] sample = new byte[] { 1, 2, 3, 4, 5 };
        String expectedBase64 = Base64.getEncoder().encodeToString(sample);
        String expectedJsonString = "\"" + expectedBase64 + "\"";

        Writer output = new StringWriter();
        WriterContext context = Mockito.mock(WriterContext.class);
        ByteArrayWriter writer = new ByteArrayWriter();

        // Act: invoke the method under test
        writer.writePrimitiveForm(sample, output, context);

        // Assert: the writer should have produced a quoted Base64 string
        assertEquals(expectedJsonString, output.toString());
    }
}
