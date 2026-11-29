package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.LongWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class LongWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange
        LongWriter longWriter = new LongWriter();
        WriterContext mockContext = Mockito.mock(WriterContext.class);
        Writer output = new StringWriter();

        // Act – write a positive long value
        longWriter.writePrimitiveForm(Long.valueOf(123456789L), output, mockContext);
        String resultPositive = output.toString();

        // Reset the writer for the next case
        output = new StringWriter();

        // Act – write a negative long value
        longWriter.writePrimitiveForm(Long.valueOf(-987654321L), output, mockContext);
        String resultNegative = output.toString();

        // Assert
        assertEquals("123456789", resultPositive);
        assertEquals("-987654321", resultNegative);
    }
}
