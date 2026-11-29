package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.writers.LongWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;

/**
 * Tests for {@link LongWriter#writePrimitiveForm(Object, Writer, WriterContext)}.
 */
public class LongWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange
        LongWriter longWriter = new LongWriter();
        WriterContext context = Mockito.mock(WriterContext.class); // context is not used for this simple case
        StringWriter output = new StringWriter();

        Long value = 123456789012345L;

        // Act
        longWriter.writePrimitiveForm(value, output, context);

        // Assert
        assertEquals("The LongWriter should write the numeric value without any decoration",
                value.toString(), output.toString());
    }
}
