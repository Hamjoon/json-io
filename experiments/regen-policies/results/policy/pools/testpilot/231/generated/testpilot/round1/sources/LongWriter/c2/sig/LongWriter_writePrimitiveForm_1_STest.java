package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.LongWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.assertEquals;

public class LongWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange
        LongWriter longWriter = new LongWriter();
        Writer output = new StringWriter();
        WriterContext context = Mockito.mock(WriterContext.class);

        // Act – write a positive long value
        longWriter.writePrimitiveForm(Long.valueOf(123L), output, context);
        // Act – write a negative long value (append to same writer)
        longWriter.writePrimitiveForm(Long.valueOf(-456L), output, context);

        // Assert
        // The writer should have written the two numbers consecutively without any extra characters.
        assertEquals("123-456", output.toString());
    }
}
