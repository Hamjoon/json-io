package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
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

        // Mock WriterContext and its WriteOptions to avoid NPE inside LongWriter
        WriterContext context = Mockito.mock(WriterContext.class);
        WriteOptions writeOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(context.getWriteOptions()).thenReturn(writeOptions);
        // The default behaviour is to write longs as numbers, not as quoted strings
        Mockito.when(writeOptions.isWriteLongsAsStrings()).thenReturn(false);

        StringWriter output = new StringWriter();

        Long value = 123456789012345L;

        // Act
        longWriter.writePrimitiveForm(value, output, context);

        // Assert
        assertEquals("The LongWriter should write the numeric value without any decoration",
                value.toString(), output.toString());
    }
}
