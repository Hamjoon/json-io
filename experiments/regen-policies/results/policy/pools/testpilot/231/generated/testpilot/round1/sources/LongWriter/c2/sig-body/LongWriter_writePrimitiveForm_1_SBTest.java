package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.Writers;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class LongWriter_writePrimitiveForm_1_SBTest {

    @Test
    public void testWritePrimitiveForm() throws IOException {
        // Arrange
        LongWriter longWriter = new LongWriter();
        StringWriter output = new StringWriter();

        WriterContext mockContext = Mockito.mock(WriterContext.class);
        Writers.WriteOptions mockOptions = Mockito.mock(Writers.WriteOptions.class);
        Mockito.when(mockContext.getWriteOptions()).thenReturn(mockOptions);

        // ---- Case 1: write longs as strings (quoted) ----
        Mockito.when(mockOptions.isWriteLongsAsStrings()).thenReturn(true);
        longWriter.writePrimitiveForm(12345L, output, mockContext);
        assertEquals("\"12345\"", output.toString());

        // Reset output for the next case
        output.getBuffer().setLength(0);

        // ---- Case 2: write longs as plain numbers ----
        Mockito.when(mockOptions.isWriteLongsAsStrings()).thenReturn(false);
        longWriter.writePrimitiveForm(12345L, output, mockContext);
        assertEquals("12345", output.toString());
    }
}
