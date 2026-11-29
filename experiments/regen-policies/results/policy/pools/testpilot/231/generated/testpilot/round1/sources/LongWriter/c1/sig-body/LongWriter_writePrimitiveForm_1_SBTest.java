package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.writers.LongWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LongWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange
        LongWriter longWriter = new LongWriter();

        // Mock the WriterContext and its WriteOptions
        WriterContext mockContext = mock(WriterContext.class);
        WriteOptions mockOptions = mock(WriteOptions.class);
        when(mockContext.getWriteOptions()).thenReturn(mockOptions);

        // First scenario: writeLongsAsStrings = true
        when(mockOptions.isWriteLongsAsStrings()).thenReturn(true);
        Writer outputAsString = new StringWriter();
        longWriter.writePrimitiveForm(123L, outputAsString, mockContext);
        assertEquals("\"123\"", outputAsString.toString());

        // Second scenario: writeLongsAsStrings = false
        when(mockOptions.isWriteLongsAsStrings()).thenReturn(false);
        Writer outputAsNumber = new StringWriter();
        longWriter.writePrimitiveForm(456L, outputAsNumber, mockContext);
        assertEquals("456", outputAsNumber.toString());
    }
}
