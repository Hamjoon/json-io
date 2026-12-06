package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class LongWriter_writePrimitiveForm_1_STest {

    @Test
    public void testWritePrimitiveForm() throws Exception {
        // Arrange
        LongWriter longWriter = new LongWriter();
        StringWriter output = new StringWriter();

        // Mock WriterContext and its WriteOptions to avoid NPE
        WriterContext context = Mockito.mock(WriterContext.class);
        WriteOptions writeOptions = Mockito.mock(WriteOptions.class);
        // The default behaviour of LongWriter is to write numbers as plain numbers,
        // not as quoted strings, so we return false here.
        Mockito.when(writeOptions.isWriteLongsAsStrings()).thenReturn(false);
        Mockito.when(context.getWriteOptions()).thenReturn(writeOptions);

        // Act – write a positive long value
        longWriter.writePrimitiveForm(Long.valueOf(1234567890123L), output, context);

        // Assert – the writer should contain the exact decimal representation
        assertEquals("1234567890123", output.toString());

        // Act – write a negative long value (reuse the same StringWriter)
        output.getBuffer().setLength(0); // clear the buffer
        longWriter.writePrimitiveForm(Long.valueOf(-42L), output, context);

        // Assert – the writer should contain the negative representation
        assertEquals("-42", output.toString());
    }
}
